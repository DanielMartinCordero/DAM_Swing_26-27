package com.club.rendimiento.calculo;

import java.util.List;

/**
 * Estadísticos descriptivos de una serie. cv es null cuando la media es 0.
 */
public record ResumenEstadistico(int n, double media, double mediana, double minimo,
                                 double maximo, double desviacion, Double cv) {

    /** Devuelve null si la serie está vacía (no hay nada que resumir). */
    public static ResumenEstadistico de(List<Double> valores) {
        if (valores == null || valores.isEmpty()) return null;
        return new ResumenEstadistico(valores.size(),
                Estadistica.media(valores),
                Estadistica.mediana(valores),
                Estadistica.minimo(valores),
                Estadistica.maximo(valores),
                Estadistica.desviacionTipica(valores),
                Estadistica.coeficienteVariacion(valores));
    }
}
