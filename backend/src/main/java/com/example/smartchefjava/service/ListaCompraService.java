package com.example.smartchefjava.service;

import com.example.smartchefjava.dto.request.CerrarListaRequest;
import com.example.smartchefjava.dto.request.ListaDesdeRecetaRequest;
import com.example.smartchefjava.dto.response.DespensaResponse;
import com.example.smartchefjava.dto.response.ListaCompraResponse;

import java.util.List;

public interface ListaCompraService {

  ListaCompraResponse anadirDesdeReceta(ListaDesdeRecetaRequest peticion);

  List<DespensaResponse> cerrar(Integer id, CerrarListaRequest peticion);
}
