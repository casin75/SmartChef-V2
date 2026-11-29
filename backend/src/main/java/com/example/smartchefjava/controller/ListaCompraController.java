package com.example.smartchefjava.controller;

import com.example.smartchefjava.dto.request.CerrarListaRequest;
import com.example.smartchefjava.dto.request.ListaDesdeRecetaRequest;
import com.example.smartchefjava.dto.response.DespensaResponse;
import com.example.smartchefjava.dto.response.ListaCompraResponse;
import com.example.smartchefjava.service.ListaCompraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Listas de la compra", description = "Lo que me falta comprar")
@RestController
@RequestMapping("/api/v1/listas-compra")
@RequiredArgsConstructor
public class ListaCompraController {

  private final ListaCompraService listaCompraService;

  // POST /api/v1/listas-compra/desde-receta
  @Operation(summary = "Añadir a mi lista lo que me falta para una receta")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Ingredientes añadidos a la lista"),
    @ApiResponse(responseCode = "400", description = "Datos no válidos", content = @Content),
    @ApiResponse(responseCode = "404", description = "No existe el usuario o la receta", content = @Content),
    @ApiResponse(responseCode = "422", description = "Ya tengo todo lo necesario", content = @Content)
  })
  @PostMapping("/desde-receta")
  public ListaCompraResponse desdeReceta(@Valid @RequestBody ListaDesdeRecetaRequest peticion) {
    return listaCompraService.anadirDesdeReceta(peticion);
  }

  // PATCH /api/v1/listas-compra/1/cerrar
  @Operation(summary = "Cerrar la lista: lo comprado pasa a la despensa")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Lista cerrada; devuelve la despensa actualizada"),
    @ApiResponse(responseCode = "404", description = "No existe la lista", content = @Content),
    @ApiResponse(responseCode = "422", description = "No hay lista abierta o se marca algo que no está en ella", content = @Content)
  })
  @PatchMapping("/{id}/cerrar")
  public List<DespensaResponse> cerrar(
    @Parameter(description = "Id de la lista (es el del usuario: una lista por persona)", example = "1")
    @PathVariable Integer id,
    @Valid @RequestBody CerrarListaRequest peticion) {
    return listaCompraService.cerrar(id, peticion);
  }
}
