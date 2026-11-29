package com.example.smartchefjava.service;

import com.example.smartchefjava.dto.request.DespensaRequest;
import com.example.smartchefjava.dto.response.DespensaResponse;

import java.util.List;

public interface DespensaService {

  List<DespensaResponse> listar(Integer usuarioId);

  // Devuelve null si la cantidad es 0 (se ha quitado de la despensa)
  DespensaResponse guardar(Integer usuarioId, Integer ingredienteId, DespensaRequest peticion);
}
