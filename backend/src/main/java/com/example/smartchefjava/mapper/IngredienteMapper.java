package com.example.smartchefjava.mapper;

import com.example.smartchefjava.dto.response.DespensaResponse;
import com.example.smartchefjava.dto.response.IngredienteResponse;
import com.example.smartchefjava.modelos.Despensa;
import com.example.smartchefjava.modelos.Ingrediente;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IngredienteMapper {

  IngredienteResponse aResponse(Ingrediente ingrediente);

  // Aplanar: del ingrediente de la despensa solo queremos su id y su nombre
  @Mapping(target = "idIngrediente", source = "ingrediente.id")
  @Mapping(target = "nombre", source = "ingrediente.nombre")
  DespensaResponse aDespensaResponse(Despensa despensa);

  List<DespensaResponse> aDespensaResponse(List<Despensa> despensa);
}
