package com.example.smartchefjava.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

// Un ingrediente de mi despensa, con lo que tengo y cuándo caduca
public record DespensaResponse(
  Integer idIngrediente,
  String nombre,
  BigDecimal cantidad,
  LocalDate caducidad
) {
}
