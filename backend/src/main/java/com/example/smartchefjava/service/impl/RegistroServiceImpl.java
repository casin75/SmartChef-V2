package com.example.smartchefjava.service.impl;

import com.example.smartchefjava.dto.request.RegistroRequest;
import com.example.smartchefjava.dto.response.DiaSemanaResponse;
import com.example.smartchefjava.dto.response.RegistroResponse;
import com.example.smartchefjava.exception.ConflictoException;
import com.example.smartchefjava.exception.RecursoNoEncontradoException;
import com.example.smartchefjava.exception.ReglaNegocioException;
import com.example.smartchefjava.modelos.Despensa;
import com.example.smartchefjava.modelos.DespensaId;
import com.example.smartchefjava.modelos.Receta;
import com.example.smartchefjava.modelos.RecetaIngrediente;
import com.example.smartchefjava.modelos.Usuario;
import com.example.smartchefjava.modelos.UsuarioReceta;
import com.example.smartchefjava.repository.DespensaRepository;
import com.example.smartchefjava.repository.RecetaRepository;
import com.example.smartchefjava.repository.UsuarioRecetaRepository;
import com.example.smartchefjava.repository.UsuarioRepository;
import com.example.smartchefjava.service.RegistroService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class RegistroServiceImpl implements RegistroService {

  private final UsuarioRecetaRepository usuarioRecetaRepository;
  private final UsuarioRepository usuarioRepository;
  private final RecetaRepository recetaRepository;
  private final DespensaRepository despensaRepository;

  // RN-07: uno por día y momento (409), sin fechas futuras (422) y, si se pide, se descuenta de la despensa
  @Override
  @Transactional
  public RegistroResponse registrar(RegistroRequest peticion) {
    Usuario usuario = usuarioRepository.findById(peticion.usuarioId())
      .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + peticion.usuarioId()));
    Receta receta = recetaRepository.buscarDetalleConIngredientes(peticion.recetaId())
      .orElseThrow(() -> new RecursoNoEncontradoException("No existe la receta con id " + peticion.recetaId()));

    if (peticion.fecha().isAfter(LocalDate.now())) {
      throw new ReglaNegocioException("No se puede registrar una comida en una fecha futura");
    }

    boolean yaHay = usuarioRecetaRepository.existsByUsuarioIdAndTipoAndFechaBetween(
      usuario.getId(), peticion.momento(),
      peticion.fecha().atStartOfDay(), peticion.fecha().atTime(LocalTime.MAX));
    if (yaHay) {
      throw new ConflictoException("Ya tienes registrado " + nombreMomento(peticion.momento())
        + " del " + peticion.fecha());
    }

    if (Boolean.TRUE.equals(peticion.descontarDespensa())) {
      descontarDespensa(usuario.getId(), receta);
    }

    UsuarioReceta registro = new UsuarioReceta();
    registro.setUsuario(usuario);
    registro.setReceta(receta);
    registro.setFecha(peticion.fecha().atTime(horaMomento(peticion.momento())));
    registro.setTipo(peticion.momento());

    UsuarioReceta guardado = usuarioRecetaRepository.save(registro);
    log.info("Registro {}: usuario {} cocinó «{}»", guardado.getId(), usuario.getId(), receta.getNombre());
    return aResponse(guardado);
  }

  // La semana (de lunes a domingo) del día que me pasan, con las calorías de cada día
  @Override
  public List<DiaSemanaResponse> semana(Integer usuarioId, LocalDate fecha) {
    usuarioRepository.findById(usuarioId)
      .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + usuarioId));

    LocalDate lunes = fecha.with(DayOfWeek.MONDAY);
    LocalDate domingo = lunes.plusDays(6);
    List<UsuarioReceta> registros = usuarioRecetaRepository.findByUsuarioIdAndFechaBetweenOrderByFechaAsc(
      usuarioId, lunes.atStartOfDay(), domingo.atTime(LocalTime.MAX));

    List<DiaSemanaResponse> dias = new ArrayList<>();
    for (int i = 0; i < 7; i++) {
      LocalDate dia = lunes.plusDays(i);
      List<RegistroResponse> comidas = new ArrayList<>();
      BigDecimal kcalTotales = BigDecimal.ZERO;

      for (UsuarioReceta registro : registros) {
        if (registro.getFecha().toLocalDate().equals(dia)) {
          RegistroResponse comida = aResponse(registro);
          comidas.add(comida);
          kcalTotales = kcalTotales.add(comida.kcal());
        }
      }
      dias.add(new DiaSemanaResponse(dia, kcalTotales, comidas));
    }
    return dias;
  }

  // Resta de la despensa lo que lleva la receta, sin bajar de cero
  private void descontarDespensa(Integer usuarioId, Receta receta) {
    for (RecetaIngrediente ri : receta.getIngredientes()) {
      Optional<Despensa> enCasa = despensaRepository.findById(new DespensaId(usuarioId, ri.getIngrediente().getId()));
      if (enCasa.isPresent()) {
        Despensa despensa = enCasa.get();
        BigDecimal queda = despensa.getCantidad().subtract(ri.getCantidad());
        if (queda.compareTo(BigDecimal.ZERO) < 0) {
          queda = BigDecimal.ZERO;
        }
        despensa.setCantidad(queda);
      }
    }
  }

  private RegistroResponse aResponse(UsuarioReceta registro) {
    Receta receta = registro.getReceta();
    return new RegistroResponse(registro.getId(), registro.getFecha().toLocalDate(), registro.getTipo(),
      receta.getId(), receta.getNombre(), kcalPorRacion(receta));
  }

  // Calorías por ración: SUM(cantidad * kcal) de sus ingredientes entre las raciones.
  // Las kcal de cada ingrediente son por cada 100 (g o ml), por eso se divide entre 100
  private BigDecimal kcalPorRacion(Receta receta) {
    BigDecimal total = recetaRepository.calcularKcalTotal(receta.getId());
    if (total == null) {
      return BigDecimal.ZERO;
    }
    return total.divide(BigDecimal.valueOf(100L * receta.getRaciones()), 2, RoundingMode.HALF_UP);
  }

  private String nombreMomento(Integer momento) {
    if (momento == 1) return "el desayuno";
    if (momento == 2) return "la comida";
    return "la cena";
  }

  private LocalTime horaMomento(Integer momento) {
    if (momento == 1) return LocalTime.of(8, 0);
    if (momento == 2) return LocalTime.of(14, 0);
    return LocalTime.of(21, 0);
  }
}
