package com.example.smartchefjava.controller;

import com.example.smartchefjava.dto.request.RegistroRequest;
import com.example.smartchefjava.dto.response.DiaSemanaResponse;
import com.example.smartchefjava.dto.response.RegistroResponse;
import com.example.smartchefjava.service.RegistroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Registros", description = "Lo que he cocinado cada día")
@RestController
@RequestMapping("/api/v1/registros")
@RequiredArgsConstructor
public class RegistroController {

  private final RegistroService registroService;

  // POST /api/v1/registros
  @Operation(summary = "Registrar lo que he cocinado")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Comida registrada"),
    @ApiResponse(responseCode = "400", description = "Datos no válidos", content = @Content),
    @ApiResponse(responseCode = "404", description = "No existe el usuario o la receta", content = @Content),
    @ApiResponse(responseCode = "409", description = "Ya hay un registro ese día en ese momento", content = @Content),
    @ApiResponse(responseCode = "422", description = "Fecha futura", content = @Content)
  })
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public RegistroResponse registrar(@Valid @RequestBody RegistroRequest peticion) {
    return registroService.registrar(peticion);
  }

  // GET /api/v1/registros/semana?fecha=2026-11-29&usuarioId=1
  @Operation(summary = "Mi semana día a día con las calorías totales")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Los 7 días de la semana"),
    @ApiResponse(responseCode = "404", description = "No existe el usuario", content = @Content)
  })
  @GetMapping("/semana")
  public List<DiaSemanaResponse> semana(
    @Parameter(description = "Id del usuario", example = "1") @RequestParam Integer usuarioId,
    @Parameter(description = "Un día cualquiera de la semana", example = "2026-11-29") @RequestParam LocalDate fecha) {
    return registroService.semana(usuarioId, fecha);
  }
}
