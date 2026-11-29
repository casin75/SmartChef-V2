package com.example.smartchefjava.dto.response;

import java.math.BigDecimal;

// Un ingrediente del catálogo común
public record IngredienteResponse(
  Integer id,
  String nombre,
  Integer unidadMedida,   // 1 = gramos, 2 = mililitros, 3 = unidades
  BigDecimal kcal,
  BigDecimal precio
) {
}
