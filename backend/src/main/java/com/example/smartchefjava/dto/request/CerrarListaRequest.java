package com.example.smartchefjava.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;

import java.util.List;

// Al volver del súper: las líneas que he comprado pasan a la despensa
public record CerrarListaRequest(
  @Schema(description = "Lo que he comprado")
  List<@Valid CompraRequest> comprados
) {
}
