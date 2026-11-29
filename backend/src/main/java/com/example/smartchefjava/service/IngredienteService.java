package com.example.smartchefjava.service;

import com.example.smartchefjava.dto.response.IngredienteResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IngredienteService {

  Page<IngredienteResponse> listar(String texto, Pageable pageable);
}
