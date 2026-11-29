package com.example.smartchefjava.dto.response;

// Una fila del informe de recetas populares
public record RecetaPopularResponse(
  Integer recetaId,
  String nombre,
  Long vecesCocinada,
  Long vecesGuardada
) {
}
