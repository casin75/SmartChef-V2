package com.example.smartchefjava.service.impl;

import com.example.smartchefjava.dto.response.IngredienteResponse;
import com.example.smartchefjava.mapper.IngredienteMapper;
import com.example.smartchefjava.modelos.Ingrediente;
import com.example.smartchefjava.repository.IngredienteRepository;
import com.example.smartchefjava.service.IngredienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IngredienteServiceImpl implements IngredienteService {

  private final IngredienteRepository ingredienteRepository;
  private final IngredienteMapper ingredienteMapper;

  @Override
  public Page<IngredienteResponse> listar(String texto, Pageable pageable) {
    Page<Ingrediente> ingredientes = (texto == null || texto.isBlank())
      ? ingredienteRepository.findAll(pageable)
      : ingredienteRepository.findByNombreContainingIgnoreCase(texto.trim(), pageable);

    return ingredientes.map(ingredienteMapper::aResponse);
  }
}
