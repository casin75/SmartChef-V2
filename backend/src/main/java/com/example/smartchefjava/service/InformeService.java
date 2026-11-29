package com.example.smartchefjava.service;

import com.example.smartchefjava.dto.response.RecetaPopularResponse;

import java.time.LocalDate;
import java.util.List;

public interface InformeService {

  List<RecetaPopularResponse> recetasPopulares(LocalDate desde, LocalDate hasta);
}
