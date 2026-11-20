package com.club.rendimiento.datos;

import com.club.rendimiento.modelo.Club;
import com.club.rendimiento.modelo.DatosInvalidosException;
import com.club.rendimiento.modelo.Deportista;
import com.club.rendimiento.modelo.Entrenamiento;
import com.club.rendimiento.modelo.PruebaRendimiento;
import java.time.LocalDate;
import java.util.Random;

/**
 * Genera un conjunto de datos de prueba reproducible (semilla fija): 3 deportistas,
 * 10 semanas de entrenamiento (07/09/2026 - 15/11/2026) y sus tests de 5 km.
 * Se pasan por el Club, así que también se validan.
 */
public final class DatosPrueba {

    public static final LocalDate INICIO = LocalDate.of(2026, 9, 7);   // lunes
    public static final int SEMANAS = 10;

    private DatosPrueba() { }

    public static Club crear() {
        Club club = new Club("Club Atletismo Henares");
        Random rnd = new Random(2026);
        try {
            club.altaDeportista(new Deportista("A001", "Lucía Fernández Ruiz", 22, "Sénior",
                    "Bajar de 18:30 en 5 km", 1190, "imagenes/fotos/A001.png"));
            club.altaDeportista(new Deportista("A002", "Marcos Gil Navarro", 19, "Sub-20",
                    "Top 20 en el Cross de Alcalá", 1110, "imagenes/fotos/A002.png"));
            club.altaDeportista(new Deportista("A003", "Sara Domínguez Prieto", 34, "Máster",
                    "Mantenerse por debajo de 21:00", 1255, null));   // sin foto: se usará la genérica

            for (int w = 0; w < SEMANAS; w++) {
                // A001: carga progresiva con semanas de descarga (3 y 7)
                double f = (1 + 0.04 * w) * (w == 3 || w == 7 ? 0.7 : 1.0);
                sesion(club, rnd, "A001", w, 0, "Rodaje", 50 * f, 5);
                sesion(club, rnd, "A001", w, 2, "Series", 55 * f, 8);
                sesion(club, rnd, "A001", w, 4, "Fuerza", 40, 5);
                sesion(club, rnd, "A001", w, 6, "Tirada larga", 75 * f, 6);

                // A002: carga estable pero irregular
                double g = 0.85 + rnd.nextDouble() * 0.35;
                sesion(club, rnd, "A002", w, 1, "Rodaje", 45 * g, 5);
                sesion(club, rnd, "A002", w, 3, "Series", 50 * g, 8);
                sesion(club, rnd, "A002", w, 5, "Fartlek", 50 * g, 7);
                sesion(club, rnd, "A002", w, 6, "Tirada larga", 70 * g, 6);

                // A003: menos sesiones y una semana sin entrenar (5)
                if (w != 5) {
                    sesion(club, rnd, "A003", w, 0, "Rodaje", 40, 4);
                    sesion(club, rnd, "A003", w, 3, "Cuestas", 45, 7);
                    sesion(club, rnd, "A003", w, 5, "Recuperación", 35, 3);
                }
            }

            int[] semA = {0, 2, 4, 6, 8, 9};
            int[] marcaA = {1188, 1181, 1168, 1165, 1150, 1153};
            for (int i = 0; i < semA.length; i++) prueba(club, "A001", semA[i], marcaA[i]);

            int[] semB = {1, 3, 5, 7, 9};
            int[] marcaB = {1112, 1116, 1109, 1118, 1111};
            for (int i = 0; i < semB.length; i++) prueba(club, "A002", semB[i], marcaB[i]);

            prueba(club, "A003", 2, 1262);
            prueba(club, "A003", 8, 1250);
        } catch (DatosInvalidosException e) {
            throw new IllegalStateException("Los datos de prueba no son válidos: " + e.getMessage(), e);
        }
        return club;
    }

    private static void sesion(Club club, Random rnd, String id, int semana, int dia, String tipo,
                               double minutosBase, int rpeBase) throws DatosInvalidosException {
        LocalDate fecha = INICIO.plusWeeks(semana).plusDays(dia);
        int minutos = (int) Math.round(minutosBase + rnd.nextInt(11) - 5);
        int rpe = Math.max(1, Math.min(10, rpeBase + rnd.nextInt(3) - 1));
        double ritmo = switch (tipo) {
            case "Series" -> 4.5;
            case "Tirada larga" -> 5.4;
            case "Fartlek" -> 4.9;
            case "Cuestas" -> 5.8;
            case "Recuperación" -> 6.4;
            case "Fuerza" -> 0;
            default -> 5.1;
        };
        int fcBase = switch (tipo) {
            case "Series" -> 168;
            case "Fartlek" -> 160;
            case "Cuestas" -> 162;
            case "Tirada larga" -> 150;
            case "Fuerza" -> 115;
            case "Recuperación" -> 130;
            default -> 145;
        };
        double km = ritmo == 0 ? 0 : Math.round(minutos / (ritmo + rnd.nextDouble() * 0.4 - 0.2) * 100) / 100.0;
        club.altaEntrenamiento(new Entrenamiento(fecha, id, tipo, minutos, km, fcBase + rnd.nextInt(9) - 4, rpe));
    }

    private static void prueba(Club club, String id, int semana, int marca) throws DatosInvalidosException {
        club.altaPrueba(new PruebaRendimiento(id, INICIO.plusWeeks(semana).plusDays(5), marca)); // sábado
    }
}
