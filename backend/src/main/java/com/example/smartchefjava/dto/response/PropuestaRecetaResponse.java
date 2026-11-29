package com.example.smartchefjava.dto.response;

import java.math.BigDecimal;
import java.util.List;

// Una receta propuesta con el % de ingredientes que tengo y los que me faltan
public record PropuestaRecetaResponse(
  Integer id,
  String nombre,
  BigDecimal porcentaje,
  List<String> faltan
) {
}
