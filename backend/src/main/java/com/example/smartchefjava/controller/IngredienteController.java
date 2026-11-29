package com.example.smartchefjava.controller;

import com.example.smartchefjava.dto.response.IngredienteResponse;
import com.example.smartchefjava.service.IngredienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Ingredientes", description = "Catálogo común de ingredientes")
@RestController
@RequestMapping("/api/v1/ingredientes")
@RequiredArgsConstructor
public class IngredienteController {

  private final IngredienteService ingredienteService;

  // GET /api/v1/ingredientes?texto=pat&page=0&size=10
  @Operation(summary = "Buscar ingredientes del catálogo, paginado")
  @GetMapping
  public Page<IngredienteResponse> listar(
    @Parameter(description = "Parte del nombre", example = "pat")
    @RequestParam(required = false) String texto,
    @PageableDefault(size = 10, sort = "nombre") Pageable pageable) {
    return ingredienteService.listar(texto, pageable);
  }
}
