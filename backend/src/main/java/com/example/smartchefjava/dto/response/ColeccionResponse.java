package com.example.smartchefjava.dto.response;

import java.util.List;

// Una colección con sus recetas
public record ColeccionResponse(
  Integer id,
  String nombre,
  List<RecetaResumenResponse> recetas
) {
}
