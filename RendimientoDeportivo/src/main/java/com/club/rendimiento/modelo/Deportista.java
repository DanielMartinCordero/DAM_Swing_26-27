package com.club.rendimiento.modelo;

import java.io.Serializable;

/**
 * Ficha básica de un atleta del club.
 * La marca inicial de 5 km se guarda en segundos para facilitar los cálculos.
 */
public class Deportista implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String nombre;
    private int edad;
    private String categoria;
    private String objetivo;
    private int marcaInicial5k;   // segundos
    private String rutaFoto;      // puede ser null o vacía

    public Deportista(String id, String nombre, int edad, String categoria,
                      String objetivo, int marcaInicial5k, String rutaFoto) {
        this.id = id == null ? null : id.trim();
        this.nombre = nombre == null ? null : nombre.trim();
        this.edad = edad;
        this.categoria = categoria == null ? null : categoria.trim();
        this.objetivo = objetivo == null ? null : objetivo.trim();
        this.marcaInicial5k = marcaInicial5k;
        this.rutaFoto = rutaFoto == null || rutaFoto.isBlank() ? null : rutaFoto.trim();
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public int getEdad() { return edad; }
    public String getCategoria() { return categoria; }
    public String getObjetivo() { return objetivo; }
    public int getMarcaInicial5k() { return marcaInicial5k; }
    public String getRutaFoto() { return rutaFoto; }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setEdad(int edad) { this.edad = edad; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public void setObjetivo(String objetivo) { this.objetivo = objetivo; }
    public void setMarcaInicial5k(int marcaInicial5k) { this.marcaInicial5k = marcaInicial5k; }
    public void setRutaFoto(String rutaFoto) { this.rutaFoto = rutaFoto; }

    @Override
    public String toString() {
        return id + " - " + nombre;
    }
}
