package com.club.rendimiento.modelo;

import com.club.rendimiento.calculo.CalculadoraIndicadores;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Una sesión de entrenamiento de un deportista.
 */
public class Entrenamiento implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Tipos de sesión disponibles en la interfaz. "Fuerza" es el único que admite 0 km. */
    public static final String[] TIPOS = {
        "Rodaje", "Series", "Tirada larga", "Fartlek", "Cuestas", "Recuperación", "Fuerza"
    };
    public static final String TIPO_SIN_DISTANCIA = "Fuerza";

    private int id;                 // lo asigna el Club
    private LocalDate fecha;
    private String idDeportista;
    private String tipo;
    private int duracionMin;
    private double distanciaKm;
    private int fcMedia;
    private int rpe;                // 1..10

    public Entrenamiento(LocalDate fecha, String idDeportista, String tipo, int duracionMin,
                         double distanciaKm, int fcMedia, int rpe) {
        this.fecha = fecha;
        this.idDeportista = idDeportista;
        this.tipo = tipo;
        this.duracionMin = duracionMin;
        this.distanciaKm = distanciaKm;
        this.fcMedia = fcMedia;
        this.rpe = rpe;
    }

    /** Carga de la sesión (UA). La fórmula está en un único sitio: CalculadoraIndicadores. */
    public double getCarga() {
        return CalculadoraIndicadores.cargaSesion(duracionMin, rpe);
    }

    /** Ritmo medio en min/km, o null si no hay distancia. */
    public Double getRitmo() {
        return distanciaKm > 0 ? duracionMin / distanciaKm : null;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public LocalDate getFecha() { return fecha; }
    public String getIdDeportista() { return idDeportista; }
    public String getTipo() { return tipo; }
    public int getDuracionMin() { return duracionMin; }
    public double getDistanciaKm() { return distanciaKm; }
    public int getFcMedia() { return fcMedia; }
    public int getRpe() { return rpe; }
}
