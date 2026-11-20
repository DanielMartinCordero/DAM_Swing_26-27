package com.club.rendimiento.calculo;

import com.club.rendimiento.modelo.Deportista;

/**
 * Fila de la comparativa entre deportistas. Las cuatro magnitudes se muestran por separado;
 * la puntuación compuesta (0-100) se obtiene normalizando cada una (ver CalculadoraIndicadores).
 */
public record ComparativaDeportista(Deportista deportista, Integer mejorMarca, Integer evolucionSeg,
                                    Double kmSemanalesMedios, Double cargaSemanalMedia, Double puntuacion) {
}
