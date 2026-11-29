package com.example.smartchefjava.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

// Apuntar lo que he cocinado un día en un momento
public record RegistroRequest(
  @Schema(description = "Id del usuario", example = "1")
  @NotNull(message = "Hay que indicar el usuario")
  Integer usuarioId,

  @Schema(description = "Id de la receta cocinada", example = "3")
  @NotNull(message = "Hay que indicar la receta")
  Integer recetaId,

  @Schema(description = "Día en que se cocinó", example = "2026-11-29")
  @NotNull(message = "La fecha es obligatoria")
  LocalDate fecha,

  @Schema(description = "1 = desayuno, 2 = comida, 3 = cena", example = "2")
  @NotNull(message = "El momento es obligatorio")
  @Min(value = 1, message = "El momento va de 1 (desayuno) a 3 (cena)")
  @Max(value = 3, message = "El momento va de 1 (desayuno) a 3 (cena)")
  Integer momento,

  @Schema(description = "Si es true, se resta de la despensa lo que se ha gastado", example = "true")
  Boolean descontarDespensa
) {
}
