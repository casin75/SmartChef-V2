package com.example.smartchefjava.service;

import com.example.smartchefjava.dto.request.BusquedaIngredientesRequest;
import com.example.smartchefjava.dto.request.RecetaRequest;
import com.example.smartchefjava.dto.response.PropuestaRecetaResponse;
import com.example.smartchefjava.dto.response.RecetaDetalleResponse;
import com.example.smartchefjava.dto.response.RecetaResumenResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

// El contrato: qué se puede hacer con una receta
public interface RecetaService {

  Page<RecetaResumenResponse> listar(String nombre, Pageable pageable);

  RecetaDetalleResponse buscarPorId(Integer id);

  RecetaDetalleResponse crear(RecetaRequest peticion);

  RecetaDetalleResponse actualizar(Integer id, RecetaRequest peticion);

  void eliminar(Integer id);

  List<PropuestaRecetaResponse> buscarPorIngredientes(BusquedaIngredientesRequest peticion);
}
