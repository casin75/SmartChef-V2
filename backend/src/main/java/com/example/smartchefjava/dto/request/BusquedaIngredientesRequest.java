package com.example.smartchefjava.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

// Buscar recetas con lo que tengo: o mi despensa (usuarioId) o una lista de ingredientes
public record BusquedaIngredientesRequest(
  @Schema(description = "Usuario cuya despensa se usa si no se manda lista", example = "1")
  Integer usuarioId,

  @Schema(description = "Ids de ingredientes que tengo (si viene, se usa en lugar de la despensa)", example = "[1, 2, 3]")
  List<Integer> ingredientes
) {
}
