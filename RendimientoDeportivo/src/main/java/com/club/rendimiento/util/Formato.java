package com.club.rendimiento.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formateo común de fechas, marcas y números (formato español) para interfaz, Excel y PDF.
 */
public final class Formato {

    public static final Locale ES = Locale.forLanguageTag("es-ES");
    public static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter FECHA_CORTA = DateTimeFormatter.ofPattern("dd/MM");

    private Formato() { }

    public static String fecha(LocalDate f) {
        return f == null ? "-" : f.format(FECHA);
    }

    /** 1185 -> "19:45". */
    public static String marca(int segundos) {
        return String.format("%d:%02d", segundos / 60, segundos % 60);
    }

    public static String marca(double segundos) {
        return marca((int) Math.round(segundos));
    }

    /** 754 -> "12 h 34 min". */
    public static String duracion(int minutos) {
        int h = minutos / 60, m = minutos % 60;
        return h > 0 ? h + " h " + m + " min" : m + " min";
    }

    public static String num(double valor, int decimales) {
        NumberFormat nf = NumberFormat.getNumberInstance(ES);
        nf.setMinimumFractionDigits(decimales);
        nf.setMaximumFractionDigits(decimales);
        return nf.format(valor);
    }

    public static String num(Double valor, int decimales, String siNulo) {
        return valor == null ? siNulo : num(valor.doubleValue(), decimales);
    }

    /** -12 -> "-12 s", 8 -> "+8 s". */
    public static String diferencia(int segundos) {
        return (segundos > 0 ? "+" : "") + segundos + " s";
    }
}
