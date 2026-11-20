package com.club.rendimiento.calculo;

/**
 * Recta de mínimos cuadrados y = a + b·x, con x = semanas desde el primer test e y = marca en segundos.
 *
 * @param n          número de pruebas usadas
 * @param a          ordenada en el origen (s)
 * @param b          pendiente (s por semana). Negativa = la marca baja (mejora)
 * @param r2         coeficiente de determinación; null si todas las marcas son iguales (no definido)
 * @param xUltimo    semana del último test
 * @param prediccion marca estimada una semana después del último test (extrapolación)
 */
public record ResultadoRegresion(int n, double a, double b, Double r2, double xUltimo, double prediccion) {

    /** Por debajo de este valor absoluto de b (s/semana) se considera que la marca está estable. */
    public static final double UMBRAL_ESTABLE = 1.0;

    public double estimar(double x) {
        return a + b * x;
    }

    public String tendencia() {
        if (Math.abs(b) < UMBRAL_ESTABLE) return "estable";
        return b < 0 ? "mejora" : "empeora";
    }

    /** Con solo dos puntos la recta pasa exactamente por ambos y R² no aporta información. */
    public boolean esPocoFiable() {
        return n < 3;
    }
}
