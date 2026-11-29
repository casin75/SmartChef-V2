package com.example.smartchefjava.controller;

import com.example.smartchefjava.dto.response.ColeccionResponse;
import com.example.smartchefjava.service.ColeccionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Colecciones", description = "Mis recetas guardadas")
@RestController
@RequestMapping("/api/v1/colecciones")
@RequiredArgsConstructor
public class ColeccionController {

  private final ColeccionService coleccionService;

  // GET /api/v1/colecciones?usuarioId=1
  @Operation(summary = "Mis colecciones con sus recetas")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Colecciones del usuario"),
    @ApiResponse(responseCode = "404", description = "No existe el usuario", content = @Content)
  })
  @GetMapping
  public List<ColeccionResponse> listar(
    @Parameter(description = "Id del usuario", example = "1") @RequestParam Integer usuarioId) {
    return coleccionService.listar(usuarioId);
  }

  // PUT /api/v1/colecciones/Favoritas/recetas/3?usuarioId=1
  @Operation(summary = "Guardar una receta en una colección (la crea si no existe)")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Receta guardada en la colección"),
    @ApiResponse(responseCode = "404", description = "No existe el usuario o la receta", content = @Content),
    @ApiResponse(responseCode = "409", description = "La receta ya estaba en esa colección", content = @Content)
  })
  @PutMapping("/{nombre}/recetas/{recetaId}")
  public ColeccionResponse guardarReceta(
    @Parameter(description = "Id del usuario", example = "1") @RequestParam Integer usuarioId,
    @Parameter(description = "Nombre de la colección", example = "Favoritas") @PathVariable String nombre,
    @Parameter(description = "Id de la receta", example = "3") @PathVariable Integer recetaId) {
    return coleccionService.guardarReceta(usuarioId, nombre, recetaId);
  }
}
