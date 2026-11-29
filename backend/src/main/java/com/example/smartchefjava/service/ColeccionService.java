package com.example.smartchefjava.service;

import com.example.smartchefjava.dto.response.ColeccionResponse;

import java.util.List;

public interface ColeccionService {

  List<ColeccionResponse> listar(Integer usuarioId);

  ColeccionResponse guardarReceta(Integer usuarioId, String nombre, Integer recetaId);
}
