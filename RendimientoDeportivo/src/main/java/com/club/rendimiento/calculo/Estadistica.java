package com.club.rendimiento.calculo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Estadística descriptiva básica implementada a mano (sin librerías).
 * Se usa la desviación típica POBLACIONAL (se divide entre n), igual en todo el proyecto.
 */
public final class Estadistica {

    private Estadistica() { }

    public static double suma(List<Double> v) {
        double s = 0;
        for (double x : v) s += x;
        return s;
    }

    public static double media(List<Double> v) {
        comprobarNoVacia(v);
        return suma(v) / v.size();
    }

    public static double mediana(List<Double> v) {
        comprobarNoVacia(v);
        List<Double> o = new ArrayList<>(v);
        Collections.sort(o);
        int n = o.size();
        return n % 2 == 1 ? o.get(n / 2) : (o.get(n / 2 - 1) + o.get(n / 2)) / 2.0;
    }

    public static double minimo(List<Double> v) {
        comprobarNoVacia(v);
        return Collections.min(v);
    }

    public static double maximo(List<Double> v) {
        comprobarNoVacia(v);
        return Collections.max(v);
    }

    /** Desviación típica poblacional: sqrt( Σ(x - media)² / n ). */
    public static double desviacionTipica(List<Double> v) {
        double m = media(v);
        double sc = 0;
        for (double x : v) sc += (x - m) * (x - m);
        return Math.sqrt(sc / v.size());
    }

    /** CV = desviación / media × 100. Devuelve null si la media es 0 (no definido). */
    public static Double coeficienteVariacion(List<Double> v) {
        double m = media(v);
        if (Math.abs(m) < 1e-9) return null;
        return desviacionTipica(v) / m * 100.0;
    }

    private static void comprobarNoVacia(List<Double> v) {
        if (v == null || v.isEmpty()) {
            throw new IllegalArgumentException("No se puede calcular un estadístico sobre una serie vacía.");
        }
    }
}
