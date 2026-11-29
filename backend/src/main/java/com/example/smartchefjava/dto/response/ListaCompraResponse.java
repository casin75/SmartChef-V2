package com.example.smartchefjava.dto.response;

import java.util.List;

// Mi lista de la compra (una por persona: su id es el del usuario)
public record ListaCompraResponse(
  Integer id,
  List<LineaCompraResponse> anadidos,   // lo que se acaba de añadir desde la receta
  List<String> enLaLista                // todo lo que hay ahora en la lista, sin repetir
) {
}
