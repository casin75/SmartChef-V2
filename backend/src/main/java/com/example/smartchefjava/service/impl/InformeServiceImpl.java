package com.example.smartchefjava.service.impl;

import com.example.smartchefjava.dto.response.RecetaPopularResponse;
import com.example.smartchefjava.exception.ReglaNegocioException;
import com.example.smartchefjava.repository.ColeccionRepository;
import com.example.smartchefjava.repository.UsuarioRecetaRepository;
import com.example.smartchefjava.service.InformeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InformeServiceImpl implements InformeService {

  private final UsuarioRecetaRepository usuarioRecetaRepository;
  private final ColeccionRepository coleccionRepository;

  // Recetas más cocinadas (en las fechas pedidas) y más guardadas en colecciones
  @Override
  public List<RecetaPopularResponse> recetasPopulares(LocalDate desde, LocalDate hasta) {
    // Sin fechas: desde hace un año hasta hoy
    if (hasta == null) {
      hasta = LocalDate.now();
    }
    if (desde == null) {
      desde = hasta.minusYears(1);
    }
    if (desde.isAfter(hasta)) {
      throw new ReglaNegocioException("La fecha 'desde' no puede ser posterior a 'hasta'");
    }

    Map<Integer, String> nombres = new LinkedHashMap<>();
    Map<Integer, Long> cocinadas = new HashMap<>();
    Map<Integer, Long> guardadas = new HashMap<>();

    for (UsuarioRecetaRepository.RecetaPopularView fila
      : usuarioRecetaRepository.recetasMasCocinadasEntre(desde.atStartOfDay(), hasta.atTime(LocalTime.MAX))) {
      nombres.put(fila.getRecetaId(), fila.getNombre());
      cocinadas.put(fila.getRecetaId(), fila.getVeces());
    }
    for (UsuarioRecetaRepository.RecetaPopularView fila : coleccionRepository.recetasMasGuardadas()) {
      nombres.put(fila.getRecetaId(), fila.getNombre());
      guardadas.put(fila.getRecetaId(), fila.getVeces());
    }

    List<RecetaPopularResponse> informe = new ArrayList<>();
    for (Map.Entry<Integer, String> receta : nombres.entrySet()) {
      informe.add(new RecetaPopularResponse(receta.getKey(), receta.getValue(),
        cocinadas.getOrDefault(receta.getKey(), 0L), guardadas.getOrDefault(receta.getKey(), 0L)));
    }

    // Primero las más cocinadas y, a igualdad, las más guardadas
    informe.sort(Comparator.comparing(RecetaPopularResponse::vecesCocinada)
      .thenComparing(RecetaPopularResponse::vecesGuardada).reversed());
    return informe;
  }
}
