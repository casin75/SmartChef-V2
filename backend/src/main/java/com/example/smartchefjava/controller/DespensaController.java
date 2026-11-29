package com.example.smartchefjava.controller;

import com.example.smartchefjava.dto.request.DespensaRequest;
import com.example.smartchefjava.dto.response.DespensaResponse;
import com.example.smartchefjava.service.DespensaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Hasta que haya login con JWT, el usuario llega como parámetro (?usuarioId=1)
@Tag(name = "Despensa", description = "Lo que tengo en casa")
@RestController
@RequestMapping("/api/v1/despensa")
@RequiredArgsConstructor
public class DespensaController {

  private final DespensaService despensaService;

  // GET /api/v1/despensa?usuarioId=1
  @Operation(summary = "Mi despensa, con lo que antes caduca primero")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Despensa del usuario"),
    @ApiResponse(responseCode = "404", description = "No existe el usuario", content = @Content)
  })
  @GetMapping
  public List<DespensaResponse> listar(
    @Parameter(description = "Id del usuario", example = "1") @RequestParam Integer usuarioId) {
    return despensaService.listar(usuarioId);
  }

  // PUT /api/v1/despensa/3?usuarioId=1
  @Operation(summary = "Añadir o actualizar un ingrediente de la despensa (cantidad 0 lo elimina)")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Guardado en la despensa"),
    @ApiResponse(responseCode = "204", description = "Cantidad 0: quitado de la despensa"),
    @ApiResponse(responseCode = "400", description = "Datos no válidos", content = @Content),
    @ApiResponse(responseCode = "404", description = "No existe el usuario o el ingrediente", content = @Content)
  })
  @PutMapping("/{ingredienteId}")
  public ResponseEntity<DespensaResponse> guardar(
    @Parameter(description = "Id del usuario", example = "1") @RequestParam Integer usuarioId,
    @PathVariable Integer ingredienteId,
    @Valid @RequestBody DespensaRequest peticion) {
    DespensaResponse guardado = despensaService.guardar(usuarioId, ingredienteId, peticion);
    if (guardado == null) {
      return ResponseEntity.noContent().build();   // 204
    }
    return ResponseEntity.ok(guardado);
  }
}
