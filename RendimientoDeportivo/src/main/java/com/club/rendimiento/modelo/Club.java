package com.club.rendimiento.modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Contenedor de todos los datos del club: deportistas, sesiones y pruebas.
 * Toda alta o modificación pasa por el Validador.
 */
public class Club implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nombre;
    private final List<Deportista> deportistas = new ArrayList<>();
    private final List<Entrenamiento> entrenamientos = new ArrayList<>();
    private final List<PruebaRendimiento> pruebas = new ArrayList<>();
    private int siguienteIdEntrenamiento = 1;
    private int siguienteIdPrueba = 1;

    public Club(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() { return nombre; }

    // ------------------------------------------------------------------ Deportistas

    public List<Deportista> getDeportistas() {
        return Collections.unmodifiableList(deportistas);
    }

    public Optional<Deportista> buscarDeportista(String id) {
        if (id == null) return Optional.empty();
        return deportistas.stream().filter(d -> d.getId().equalsIgnoreCase(id.trim())).findFirst();
    }

    public void altaDeportista(Deportista d) throws DatosInvalidosException {
        Validador.validarDeportista(d);
        if (buscarDeportista(d.getId()).isPresent()) {
            throw new DatosInvalidosException("Ya existe un deportista con el identificador " + d.getId() + ".");
        }
        deportistas.add(d);
    }

    /** Sustituye los datos del deportista con el mismo identificador. */
    public void modificarDeportista(Deportista actualizado) throws DatosInvalidosException {
        Validador.validarDeportista(actualizado);
        Deportista actual = buscarDeportista(actualizado.getId())
                .orElseThrow(() -> new DatosInvalidosException("No existe el deportista " + actualizado.getId() + "."));
        deportistas.set(deportistas.indexOf(actual), actualizado);
    }

    /** Elimina al deportista y, en cascada, sus sesiones y pruebas. */
    public void eliminarDeportista(String id) throws DatosInvalidosException {
        Deportista d = buscarDeportista(id)
                .orElseThrow(() -> new DatosInvalidosException("No existe el deportista " + id + "."));
        deportistas.remove(d);
        entrenamientos.removeIf(e -> e.getIdDeportista().equalsIgnoreCase(d.getId()));
        pruebas.removeIf(p -> p.getIdDeportista().equalsIgnoreCase(d.getId()));
    }

    // ------------------------------------------------------------------ Entrenamientos

    public List<Entrenamiento> getEntrenamientos() {
        return entrenamientos.stream()
                .sorted(Comparator.comparing(Entrenamiento::getFecha).thenComparing(Entrenamiento::getId))
                .collect(Collectors.toList());
    }

    public Entrenamiento altaEntrenamiento(Entrenamiento e) throws DatosInvalidosException {
        Validador.validarEntrenamiento(e, this);
        e.setId(siguienteIdEntrenamiento++);
        entrenamientos.add(e);
        return e;
    }

    public void modificarEntrenamiento(int id, Entrenamiento nuevo) throws DatosInvalidosException {
        Validador.validarEntrenamiento(nuevo, this);
        int pos = indiceEntrenamiento(id);
        nuevo.setId(id);
        entrenamientos.set(pos, nuevo);
    }

    public void eliminarEntrenamiento(int id) throws DatosInvalidosException {
        entrenamientos.remove(indiceEntrenamiento(id));
    }

    private int indiceEntrenamiento(int id) throws DatosInvalidosException {
        for (int i = 0; i < entrenamientos.size(); i++) {
            if (entrenamientos.get(i).getId() == id) return i;
        }
        throw new DatosInvalidosException("No existe el entrenamiento " + id + ".");
    }

    /** Sesiones de un deportista entre dos fechas (incluidas), ordenadas por fecha. Null = sin límite. */
    public List<Entrenamiento> entrenamientosDe(String idDeportista, LocalDate desde, LocalDate hasta) {
        return entrenamientos.stream()
                .filter(e -> e.getIdDeportista().equalsIgnoreCase(idDeportista))
                .filter(e -> dentro(e.getFecha(), desde, hasta))
                .sorted(Comparator.comparing(Entrenamiento::getFecha).thenComparing(Entrenamiento::getId))
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ Pruebas

    public List<PruebaRendimiento> getPruebas() {
        return pruebas.stream()
                .sorted(Comparator.comparing(PruebaRendimiento::getFecha).thenComparing(PruebaRendimiento::getId))
                .collect(Collectors.toList());
    }

    public PruebaRendimiento altaPrueba(PruebaRendimiento p) throws DatosInvalidosException {
        Validador.validarPrueba(p, this);
        p.setId(siguienteIdPrueba++);
        pruebas.add(p);
        return p;
    }

    public void modificarPrueba(int id, PruebaRendimiento nueva) throws DatosInvalidosException {
        Validador.validarPrueba(nueva, this);
        int pos = indicePrueba(id);
        nueva.setId(id);
        pruebas.set(pos, nueva);
    }

    public void eliminarPrueba(int id) throws DatosInvalidosException {
        pruebas.remove(indicePrueba(id));
    }

    private int indicePrueba(int id) throws DatosInvalidosException {
        for (int i = 0; i < pruebas.size(); i++) {
            if (pruebas.get(i).getId() == id) return i;
        }
        throw new DatosInvalidosException("No existe la prueba " + id + ".");
    }

    public List<PruebaRendimiento> pruebasDe(String idDeportista, LocalDate desde, LocalDate hasta) {
        return pruebas.stream()
                .filter(p -> p.getIdDeportista().equalsIgnoreCase(idDeportista))
                .filter(p -> dentro(p.getFecha(), desde, hasta))
                .sorted(Comparator.comparing(PruebaRendimiento::getFecha).thenComparing(PruebaRendimiento::getId))
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ Utilidades

    public Optional<LocalDate> primeraFecha() {
        return todasLasFechas().min(Comparator.naturalOrder());
    }

    public Optional<LocalDate> ultimaFecha() {
        return todasLasFechas().max(Comparator.naturalOrder());
    }

    private Stream<LocalDate> todasLasFechas() {
        return Stream.concat(entrenamientos.stream().map(Entrenamiento::getFecha),
                pruebas.stream().map(PruebaRendimiento::getFecha));
    }

    private static boolean dentro(LocalDate f, LocalDate desde, LocalDate hasta) {
        return (desde == null || !f.isBefore(desde)) && (hasta == null || !f.isAfter(hasta));
    }
}
