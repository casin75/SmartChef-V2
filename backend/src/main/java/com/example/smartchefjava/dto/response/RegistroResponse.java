package com.example.smartchefjava.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

// Una comida apuntada en el historial
public record RegistroResponse(
  Integer id,
  LocalDate fecha,
  Integer momento,       // 1 = desayuno, 2 = comida, 3 = cena
  Integer recetaId,
  String receta,
  BigDecimal kcal        // calorías por ración
) {
}
