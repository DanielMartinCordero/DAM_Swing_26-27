package com.club.rendimiento.calculo;

/**
 * Correlación de Pearson entre la carga semanal y la marca del test realizado esa semana.
 *
 * @param n número de pares (semana con test)
 * @param r coeficiente; null si no se puede calcular (menos de 3 pares o varianza nula)
 */
public record ResultadoCorrelacion(int n, Double r) {

    public String fuerza() {
        if (r == null) return "no calculable";
        double v = Math.abs(r);
        if (v < 0.3) return "débil";
        if (v < 0.6) return "moderada";
        return "fuerte";
    }
}
