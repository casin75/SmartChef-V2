package com.example.smartchefjava.service.impl;

import com.example.smartchefjava.dto.request.DespensaRequest;
import com.example.smartchefjava.dto.response.DespensaResponse;
import com.example.smartchefjava.exception.RecursoNoEncontradoException;
import com.example.smartchefjava.mapper.IngredienteMapper;
import com.example.smartchefjava.modelos.Despensa;
import com.example.smartchefjava.modelos.DespensaId;
import com.example.smartchefjava.modelos.Ingrediente;
import com.example.smartchefjava.modelos.Usuario;
import com.example.smartchefjava.repository.DespensaRepository;
import com.example.smartchefjava.repository.IngredienteRepository;
import com.example.smartchefjava.repository.UsuarioRepository;
import com.example.smartchefjava.service.DespensaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class DespensaServiceImpl implements DespensaService {

  private final DespensaRepository despensaRepository;
  private final UsuarioRepository usuarioRepository;
  private final IngredienteRepository ingredienteRepository;
  private final IngredienteMapper ingredienteMapper;

  @Override
  public List<DespensaResponse> listar(Integer usuarioId) {
    buscarUsuario(usuarioId);
    // JOIN FETCH con el ingrediente y ordenado por caducidad: lo que antes caduca, primero
    return ingredienteMapper.aDespensaResponse(despensaRepository.buscarDespensaConIngredientes(usuarioId));
  }

  @Override
  @Transactional
  public DespensaResponse guardar(Integer usuarioId, Integer ingredienteId, DespensaRequest peticion) {
    Usuario usuario = buscarUsuario(usuarioId);
    Ingrediente ingrediente = ingredienteRepository.findById(ingredienteId)
      .orElseThrow(() -> new RecursoNoEncontradoException("No existe el ingrediente con id " + ingredienteId));

    DespensaId id = new DespensaId(usuarioId, ingredienteId);
    Optional<Despensa> existente = despensaRepository.findById(id);

    // Cantidad 0: se quita de la despensa
    if (peticion.cantidad().compareTo(BigDecimal.ZERO) == 0) {
      if (existente.isPresent()) {
        despensaRepository.delete(existente.get());
        log.info("Quitado de la despensa: usuario={}, ingrediente={}", usuarioId, ingredienteId);
      }
      return null;
    }

    // Si ya lo tenía lo actualizo, y si no lo añado
    Despensa despensa;
    if (existente.isPresent()) {
      despensa = existente.get();
    } else {
      despensa = new Despensa();
      despensa.setId(id);
      despensa.setUsuario(usuario);
      despensa.setIngrediente(ingrediente);
    }
    despensa.setCantidad(peticion.cantidad());
    despensa.setCaducidad(peticion.caducidad());

    return ingredienteMapper.aDespensaResponse(despensaRepository.save(despensa));
  }

  private Usuario buscarUsuario(Integer usuarioId) {
    return usuarioRepository.findById(usuarioId)
      .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + usuarioId));
  }
}
