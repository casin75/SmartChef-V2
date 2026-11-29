package com.example.smartchefjava.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// Añadir a mi lista de la compra lo que me falta para hacer una receta para X personas
public record ListaDesdeRecetaRequest(
  @Schema(description = "Id del usuario", example = "1")
  @NotNull(message = "Hay que indicar el usuario")
  Integer usuarioId,

  @Schema(description = "Id de la receta", example = "3")
  @NotNull(message = "Hay que indicar la receta")
  Integer recetaId,

  @Schema(description = "Para cuántas raciones", example = "4")
  @NotNull(message = "Las raciones son obligatorias")
  @Min(value = 1, message = "Como mínimo 1 ración")
  @Max(value = 12, message = "Como máximo 12 raciones")
  Integer raciones
) {
}
