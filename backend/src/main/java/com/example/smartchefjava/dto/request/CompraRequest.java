package com.example.smartchefjava.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

// Una línea de la lista que he comprado
public record CompraRequest(
  @Schema(description = "Id del ingrediente comprado", example = "2")
  @NotNull(message = "Hay que indicar el ingrediente")
  Integer idIngrediente,

  @Schema(description = "Cantidad comprada", example = "500")
  @NotNull(message = "La cantidad es obligatoria")
  @Positive(message = "La cantidad tiene que ser mayor que 0")
  BigDecimal cantidad,

  @Schema(description = "Fecha de caducidad", example = "2026-12-10")
  LocalDate caducidad
) {
}
