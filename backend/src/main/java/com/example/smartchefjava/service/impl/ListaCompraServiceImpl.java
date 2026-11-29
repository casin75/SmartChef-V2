package com.example.smartchefjava.service.impl;

import com.example.smartchefjava.dto.request.CerrarListaRequest;
import com.example.smartchefjava.dto.request.CompraRequest;
import com.example.smartchefjava.dto.request.ListaDesdeRecetaRequest;
import com.example.smartchefjava.dto.response.DespensaResponse;
import com.example.smartchefjava.dto.response.LineaCompraResponse;
import com.example.smartchefjava.dto.response.ListaCompraResponse;
import com.example.smartchefjava.exception.RecursoNoEncontradoException;
import com.example.smartchefjava.exception.ReglaNegocioException;
import com.example.smartchefjava.mapper.IngredienteMapper;
import com.example.smartchefjava.modelos.Despensa;
import com.example.smartchefjava.modelos.DespensaId;
import com.example.smartchefjava.modelos.Ingrediente;
import com.example.smartchefjava.modelos.Receta;
import com.example.smartchefjava.modelos.RecetaIngrediente;
import com.example.smartchefjava.modelos.Usuario;
import com.example.smartchefjava.repository.DespensaRepository;
import com.example.smartchefjava.repository.RecetaRepository;
import com.example.smartchefjava.repository.UsuarioRepository;
import com.example.smartchefjava.service.ListaCompraService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ListaCompraServiceImpl implements ListaCompraService {

  private final UsuarioRepository usuarioRepository;
  private final RecetaRepository recetaRepository;
  private final DespensaRepository despensaRepository;
  private final IngredienteMapper ingredienteMapper;

  // RN-05: escalar a las raciones, restar lo que hay en la despensa y añadir solo lo que falta
  @Override
  @Transactional
  public ListaCompraResponse anadirDesdeReceta(ListaDesdeRecetaRequest peticion) {
    Usuario usuario = buscarUsuarioConLista(peticion.usuarioId());
    Receta receta = recetaRepository.buscarDetalleConIngredientes(peticion.recetaId())
      .orElseThrow(() -> new RecursoNoEncontradoException("No existe la receta con id " + peticion.recetaId()));

    // Lo que tengo en casa (sin contar lo caducado)
    Map<Integer, BigDecimal> tengo = new HashMap<>();
    for (Despensa d : despensaRepository.findByUsuarioIdOrderByCaducidadAsc(usuario.getId())) {
      if (d.getCaducidad() == null || !d.getCaducidad().isBefore(LocalDate.now())) {
        tengo.put(d.getIngrediente().getId(), d.getCantidad());
      }
    }

    // Si la receta es para 4 y la quiero para 2, todo se multiplica por 0,5
    BigDecimal factor = BigDecimal.valueOf(peticion.raciones())
      .divide(BigDecimal.valueOf(receta.getRaciones()), 4, RoundingMode.HALF_UP);

    List<LineaCompraResponse> anadidos = new ArrayList<>();
    for (RecetaIngrediente ri : receta.getIngredientes()) {
      Ingrediente ingrediente = ri.getIngrediente();
      BigDecimal necesito = ri.getCantidad().multiply(factor);
      BigDecimal falta = necesito.subtract(tengo.getOrDefault(ingrediente.getId(), BigDecimal.ZERO));

      if (falta.compareTo(BigDecimal.ZERO) > 0) {
        // La lista es un Set: si el ingrediente ya estaba, no se repite
        usuario.getListaCompra().add(ingrediente);
        anadidos.add(new LineaCompraResponse(ingrediente.getId(), ingrediente.getNombre(),
          falta.setScale(2, RoundingMode.HALF_UP)));
      }
    }

    if (anadidos.isEmpty()) {
      throw new ReglaNegocioException("Ya tienes en la despensa todo lo necesario para «" + receta.getNombre() + "»");
    }

    log.info("Lista de la compra del usuario {}: {} ingredientes añadidos", usuario.getId(), anadidos.size());
    return new ListaCompraResponse(usuario.getId(), anadidos, nombres(usuario));
  }

  // RN-06: lo comprado pasa a la despensa y la lista se cierra (queda vacía)
  @Override
  @Transactional
  public List<DespensaResponse> cerrar(Integer id, CerrarListaRequest peticion) {
    Usuario usuario = buscarUsuarioConLista(id);

    if (usuario.getListaCompra().isEmpty()) {
      throw new ReglaNegocioException("No hay ninguna lista de la compra abierta");
    }

    List<CompraRequest> comprados = peticion.comprados() == null ? List.of() : peticion.comprados();

    for (CompraRequest compra : comprados) {
      // Solo se puede marcar como comprado lo que está en la lista
      Ingrediente ingrediente = null;
      for (Ingrediente i : usuario.getListaCompra()) {
        if (i.getId().equals(compra.idIngrediente())) {
          ingrediente = i;
        }
      }
      if (ingrediente == null) {
        throw new ReglaNegocioException("El ingrediente " + compra.idIngrediente() + " no está en la lista de la compra");
      }

      // Se suma a lo que ya hubiera en la despensa
      Optional<Despensa> existente = despensaRepository.findById(new DespensaId(usuario.getId(), ingrediente.getId()));
      Despensa despensa;
      if (existente.isPresent()) {
        despensa = existente.get();
        despensa.setCantidad(despensa.getCantidad().add(compra.cantidad()));
      } else {
        despensa = new Despensa();
        despensa.setId(new DespensaId(usuario.getId(), ingrediente.getId()));
        despensa.setUsuario(usuario);
        despensa.setIngrediente(ingrediente);
        despensa.setCantidad(compra.cantidad());
      }
      if (compra.caducidad() != null) {
        despensa.setCaducidad(compra.caducidad());
      }
      despensaRepository.save(despensa);
    }

    usuario.getListaCompra().clear();
    log.info("Lista de la compra del usuario {} cerrada: {} productos a la despensa", id, comprados.size());

    return ingredienteMapper.aDespensaResponse(despensaRepository.buscarDespensaConIngredientes(usuario.getId()));
  }

  private Usuario buscarUsuarioConLista(Integer usuarioId) {
    return usuarioRepository.buscarConListaCompra(usuarioId)
      .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + usuarioId));
  }

  private List<String> nombres(Usuario usuario) {
    List<String> nombres = new ArrayList<>();
    for (Ingrediente i : usuario.getListaCompra()) {
      nombres.add(i.getNombre());
    }
    nombres.sort(String::compareTo);
    return nombres;
  }
}
