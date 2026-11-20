package com.club.rendimiento.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Reglas de validación de los datos. Se acumulan todos los errores encontrados
 * y se lanzan juntos para que el usuario pueda corregirlos de una vez.
 */
public final class Validador {

    public static final int EDAD_MIN = 10, EDAD_MAX = 99;
    public static final int MARCA_MIN = 600, MARCA_MAX = 3600;     // 10:00 a 60:00 en 5 km
    public static final int DURACION_MIN = 1, DURACION_MAX = 600;   // minutos
    public static final int FC_MIN = 40, FC_MAX = 220;
    public static final int RPE_MIN = 1, RPE_MAX = 10;
    /** Ritmo admisible (min/km) para que distancia y duración sean compatibles. */
    public static final double RITMO_MIN = 2.5, RITMO_MAX = 15.0;
    public static final LocalDate FECHA_MINIMA = LocalDate.of(2000, 1, 1);

    private Validador() { }

    public static void validarDeportista(Deportista d) throws DatosInvalidosException {
        List<String> e = new ArrayList<>();
        if (d.getId() == null || !d.getId().matches("[A-Za-z0-9_-]{1,10}")) {
            e.add("El identificador es obligatorio (1-10 letras, números, '-' o '_').");
        }
        if (vacio(d.getNombre())) e.add("El nombre es obligatorio.");
        if (d.getEdad() < EDAD_MIN || d.getEdad() > EDAD_MAX) {
            e.add("La edad debe estar entre " + EDAD_MIN + " y " + EDAD_MAX + " años.");
        }
        if (vacio(d.getCategoria())) e.add("La categoría es obligatoria.");
        if (vacio(d.getObjetivo())) e.add("El objetivo de competición es obligatorio.");
        validarMarca(d.getMarcaInicial5k(), "La marca inicial", e);
        lanzarSiHay(e);
    }

    public static void validarEntrenamiento(Entrenamiento s, Club club) throws DatosInvalidosException {
        List<String> e = new ArrayList<>();
        if (s.getIdDeportista() == null || club.buscarDeportista(s.getIdDeportista()).isEmpty()) {
            e.add("El deportista indicado no existe.");
        }
        validarFecha(s.getFecha(), e);
        if (vacio(s.getTipo())) e.add("El tipo de sesión es obligatorio.");
        if (s.getDuracionMin() < DURACION_MIN || s.getDuracionMin() > DURACION_MAX) {
            e.add("La duración debe estar entre " + DURACION_MIN + " y " + DURACION_MAX + " minutos.");
        }
        boolean sinDistancia = Entrenamiento.TIPO_SIN_DISTANCIA.equals(s.getTipo());
        if (s.getDistanciaKm() < 0 || Double.isNaN(s.getDistanciaKm())) {
            e.add("La distancia no puede ser negativa.");
        } else if (s.getDistanciaKm() == 0 && !sinDistancia) {
            e.add("La distancia debe ser positiva (solo las sesiones de " + Entrenamiento.TIPO_SIN_DISTANCIA
                    + " admiten 0 km).");
        } else if (s.getDistanciaKm() > 0 && s.getDuracionMin() > 0) {
            double ritmo = s.getDuracionMin() / s.getDistanciaKm();
            if (ritmo < RITMO_MIN || ritmo > RITMO_MAX) {
                e.add(String.format("Distancia y duración incompatibles: ritmo de %.2f min/km "
                        + "(admitido entre %.1f y %.1f min/km).", ritmo, RITMO_MIN, RITMO_MAX));
            }
        }
        if (s.getFcMedia() < FC_MIN || s.getFcMedia() > FC_MAX) {
            e.add("La frecuencia cardiaca media debe estar entre " + FC_MIN + " y " + FC_MAX + " ppm.");
        }
        if (s.getRpe() < RPE_MIN || s.getRpe() > RPE_MAX) {
            e.add("El RPE debe estar entre " + RPE_MIN + " y " + RPE_MAX + ".");
        }
        lanzarSiHay(e);
    }

    public static void validarPrueba(PruebaRendimiento p, Club club) throws DatosInvalidosException {
        List<String> e = new ArrayList<>();
        if (p.getIdDeportista() == null || club.buscarDeportista(p.getIdDeportista()).isEmpty()) {
            e.add("El deportista indicado no existe.");
        }
        validarFecha(p.getFecha(), e);
        validarMarca(p.getMarcaSeg(), "La marca", e);
        lanzarSiHay(e);
    }

    public static void validarPeriodo(LocalDate desde, LocalDate hasta) throws DatosInvalidosException {
        if (desde == null || hasta == null) throw new DatosInvalidosException("Indica la fecha inicial y la final.");
        if (hasta.isBefore(desde)) {
            throw new DatosInvalidosException("La fecha final no puede ser anterior a la inicial.");
        }
    }

    private static void validarFecha(LocalDate f, List<String> e) {
        if (f == null) {
            e.add("La fecha es obligatoria.");
        } else if (f.isAfter(LocalDate.now())) {
            e.add("La fecha no puede ser futura.");
        } else if (f.isBefore(FECHA_MINIMA)) {
            e.add("La fecha no puede ser anterior al año 2000.");
        }
    }

    private static void validarMarca(int marca, String texto, List<String> e) {
        if (marca < MARCA_MIN || marca > MARCA_MAX) {
            e.add(texto + " de 5 km debe estar entre 10:00 y 60:00 (" + MARCA_MIN + "-" + MARCA_MAX + " s).");
        }
    }

    private static boolean vacio(String s) {
        return s == null || s.isBlank();
    }

    private static void lanzarSiHay(List<String> errores) throws DatosInvalidosException {
        if (!errores.isEmpty()) throw new DatosInvalidosException(errores);
    }
}
