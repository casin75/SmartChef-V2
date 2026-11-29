package com.example.smartchefjava.dto.response;

import java.math.BigDecimal;

// Un ingrediente que tengo que comprar y cuánto me falta
public record LineaCompraResponse(
  Integer idIngrediente,
  String nombre,
  BigDecimal cantidad
) {
}
