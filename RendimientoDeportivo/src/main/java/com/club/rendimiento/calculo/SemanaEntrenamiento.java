package com.club.rendimiento.calculo;

import com.club.rendimiento.util.Formato;
import java.time.LocalDate;

/**
 * Resumen de una semana (lunes a domingo) de un deportista.
 * Los campos nulos significan "no calculable" (datos insuficientes o división por cero).
 */
public class SemanaEntrenamiento {

    private final LocalDate lunes;
    private final boolean completa;          // la semana entera está dentro del periodo analizado
    private final double[] cargaDiaria = new double[7];
    private double km;
    private int minutos;
    private double carga;
    private int sesiones;
    private Double mediaMovil;               // null = datos insuficientes
    private Double monotonia;                // null = no definida
    private Double tension;

    SemanaEntrenamiento(LocalDate lunes, boolean completa) {
        this.lunes = lunes;
        this.completa = completa;
    }

    void sumarSesion(int diaSemana, double cargaSesion, double kmSesion, int minSesion) {
        cargaDiaria[diaSemana] += cargaSesion;
        carga += cargaSesion;
        km += kmSesion;
        minutos += minSesion;
        sesiones++;
    }

    void setMediaMovil(Double mm) { this.mediaMovil = mm; }
    void setMonotonia(Double m) { this.monotonia = m; }
    void setTension(Double t) { this.tension = t; }

    public LocalDate getLunes() { return lunes; }
    public LocalDate getDomingo() { return lunes.plusDays(6); }
    public boolean isCompleta() { return completa; }
    public double[] getCargaDiaria() { return cargaDiaria.clone(); }
    public double getKm() { return km; }
    public int getMinutos() { return minutos; }
    public double getCarga() { return carga; }
    public int getSesiones() { return sesiones; }
    public Double getMediaMovil() { return mediaMovil; }
    public Double getMonotonia() { return monotonia; }
    public Double getTension() { return tension; }

    /** Etiqueta corta para tablas y gráficos, p. ej. "07/09". */
    public String getEtiqueta() {
        return lunes.format(Formato.FECHA_CORTA);
    }

    /** Etiqueta larga, p. ej. "07/09 - 13/09". */
    public String getRango() {
        return lunes.format(Formato.FECHA_CORTA) + " - " + getDomingo().format(Formato.FECHA_CORTA);
    }
}
