package com.example.smartchefjava.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Un día de la semana con lo que comí y las calorías totales
public record DiaSemanaResponse(
  LocalDate fecha,
  BigDecimal kcalTotales,
  List<RegistroResponse> comidas
) {
}
