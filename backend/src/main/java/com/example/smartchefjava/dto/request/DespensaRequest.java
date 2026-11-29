package com.example.smartchefjava.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

// Lo que tengo en casa de un ingrediente. Cantidad 0 = lo quito de la despensa
public record DespensaRequest(
  @Schema(description = "Cantidad que tengo (0 lo elimina)", example = "500")
  @NotNull(message = "La cantidad es obligatoria")
  @PositiveOrZero(message = "La cantidad no puede ser negativa")
  BigDecimal cantidad,

  @Schema(description = "Fecha de caducidad", example = "2026-12-10")
  LocalDate caducidad
) {
}
