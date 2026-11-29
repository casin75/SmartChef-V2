package com.example.smartchefjava.controller;

import com.example.smartchefjava.dto.response.RecetaPopularResponse;
import com.example.smartchefjava.service.InformeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Informes", description = "Datos para el equipo de SmartChef")
@RestController
@RequestMapping("/api/v1/informes")
@RequiredArgsConstructor
public class InformeController {

  private final InformeService informeService;

  // GET /api/v1/informes/recetas-populares?desde=2026-01-01&hasta=2026-12-31
  @Operation(summary = "Recetas más cocinadas y más guardadas")
  @GetMapping("/recetas-populares")
  public List<RecetaPopularResponse> recetasPopulares(
    @Parameter(description = "Desde (por defecto, hace un año)", example = "2026-01-01")
    @RequestParam(required = false) LocalDate desde,
    @Parameter(description = "Hasta (por defecto, hoy)", example = "2026-12-31")
    @RequestParam(required = false) LocalDate hasta) {
    return informeService.recetasPopulares(desde, hasta);
  }
}
