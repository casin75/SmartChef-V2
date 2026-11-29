package com.example.smartchefjava.service.impl;

import com.example.smartchefjava.dto.response.ColeccionResponse;
import com.example.smartchefjava.dto.response.RecetaResumenResponse;
import com.example.smartchefjava.exception.ConflictoException;
import com.example.smartchefjava.exception.RecursoNoEncontradoException;
import com.example.smartchefjava.mapper.RecetaMapper;
import com.example.smartchefjava.modelos.Coleccion;
import com.example.smartchefjava.modelos.Receta;
import com.example.smartchefjava.modelos.Usuario;
import com.example.smartchefjava.repository.ColeccionRepository;
import com.example.smartchefjava.repository.RecetaRepository;
import com.example.smartchefjava.repository.UsuarioRepository;
import com.example.smartchefjava.service.ColeccionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ColeccionServiceImpl implements ColeccionService {

  private final ColeccionRepository coleccionRepository;
  private final UsuarioRepository usuarioRepository;
  private final RecetaRepository recetaRepository;
  private final RecetaMapper recetaMapper;

  @Override
  public List<ColeccionResponse> listar(Integer usuarioId) {
    buscarUsuario(usuarioId);

    // JOIN FETCH: las colecciones con sus recetas en una sola consulta
    List<ColeccionResponse> colecciones = new ArrayList<>();
    for (Coleccion coleccion : coleccionRepository.buscarConRecetas(usuarioId)) {
      colecciones.add(aResponse(coleccion));
    }
    colecciones.sort(Comparator.comparing(ColeccionResponse::nombre));
    return colecciones;
  }

  // RN-08: si la colección no existe se crea; una receta no puede estar dos veces en la misma
  @Override
  @Transactional
  public ColeccionResponse guardarReceta(Integer usuarioId, String nombre, Integer recetaId) {
    Usuario usuario = buscarUsuario(usuarioId);
    Receta receta = recetaRepository.findById(recetaId)
      .orElseThrow(() -> new RecursoNoEncontradoException("No existe la receta con id " + recetaId));

    Optional<Coleccion> existente = coleccionRepository.findByUsuarioIdAndNombreIgnoreCase(usuarioId, nombre.trim());
    Coleccion coleccion;
    if (existente.isPresent()) {
      coleccion = existente.get();
    } else {
      coleccion = new Coleccion();
      coleccion.setNombre(nombre.trim());
      coleccion.setUsuario(usuario);
      log.info("Colección nueva «{}» para el usuario {}", nombre, usuarioId);
    }

    if (coleccion.getRecetas().contains(receta)) {
      throw new ConflictoException("«" + receta.getNombre() + "» ya está en la colección «" + coleccion.getNombre() + "»");
    }

    coleccion.getRecetas().add(receta);
    return aResponse(coleccionRepository.save(coleccion));
  }

  private ColeccionResponse aResponse(Coleccion coleccion) {
    List<RecetaResumenResponse> recetas = new ArrayList<>();
    for (Receta receta : coleccion.getRecetas()) {
      recetas.add(recetaMapper.aResumen(receta));
    }
    recetas.sort(Comparator.comparing(RecetaResumenResponse::nombre));
    return new ColeccionResponse(coleccion.getId(), coleccion.getNombre(), recetas);
  }

  private Usuario buscarUsuario(Integer usuarioId) {
    return usuarioRepository.findById(usuarioId)
      .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + usuarioId));
  }
}
