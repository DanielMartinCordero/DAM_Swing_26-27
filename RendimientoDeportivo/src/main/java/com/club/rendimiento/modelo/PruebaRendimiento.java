package com.club.rendimiento.modelo;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Resultado de un test de 5 km. La marca se almacena en segundos.
 */
public class PruebaRendimiento implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String idDeportista;
    private LocalDate fecha;
    private int marcaSeg;

    public PruebaRendimiento(String idDeportista, LocalDate fecha, int marcaSeg) {
        this.idDeportista = idDeportista;
        this.fecha = fecha;
        this.marcaSeg = marcaSeg;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getIdDeportista() { return idDeportista; }
    public LocalDate getFecha() { return fecha; }
    public int getMarcaSeg() { return marcaSeg; }
}
