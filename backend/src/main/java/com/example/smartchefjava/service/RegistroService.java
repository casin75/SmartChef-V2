package com.example.smartchefjava.service;

import com.example.smartchefjava.dto.request.RegistroRequest;
import com.example.smartchefjava.dto.response.DiaSemanaResponse;
import com.example.smartchefjava.dto.response.RegistroResponse;

import java.time.LocalDate;
import java.util.List;

public interface RegistroService {

  RegistroResponse registrar(RegistroRequest peticion);

  List<DiaSemanaResponse> semana(Integer usuarioId, LocalDate fecha);
}
