package com.club.rendimiento.calculo;

import com.club.rendimiento.util.Formato;
import java.util.ArrayList;
import java.util.List;

/**
 * Genera textos automáticos y prudentes a partir de un AnalisisDeportista.
 * Se usan tanto en la pestaña de Análisis como en el informe PDF.
 * Nunca se hacen afirmaciones causales.
 */
public final class Interpretacion {

    private Interpretacion() { }

    /** Párrafo de resumen del periodo (sección 2 del PDF). */
    public static String resumen(AnalisisDeportista a) {
        StringBuilder sb = new StringBuilder();
        sb.append("Entre el ").append(Formato.fecha(a.getDesde())).append(" y el ").append(Formato.fecha(a.getHasta()))
          .append(", ").append(a.getDeportista().getNombre()).append(" completó ").append(a.getNumSesiones())
          .append(a.getNumSesiones() == 1 ? " sesión" : " sesiones").append(" de entrenamiento, con un total de ")
          .append(Formato.num(a.getKmTotales(), 1)).append(" km y ").append(Formato.duracion(a.getMinutosTotales()))
          .append(" de trabajo. La carga acumulada fue de ").append(Formato.num(a.getCargaTotal(), 0))
          .append(" UA (método sesión-RPE). ");
        if (a.getMejorMarca() != null) {
            sb.append("Su mejor marca en 5 km dentro del periodo fue ").append(Formato.marca(a.getMejorMarca()))
              .append(" (").append(a.getMejorMarca()).append(" s), en ").append(a.getPruebas().size())
              .append(a.getPruebas().size() == 1 ? " test realizado." : " tests realizados.");
        } else {
            sb.append("No hay tests de 5 km registrados en el periodo.");
        }
        return sb.toString();
    }

    /** Conclusión de una frase según reglas: mejora, empeora, estabilidad o datos insuficientes. */
    public static String resumenEjecutivo(AnalisisDeportista a) {
        ResultadoRegresion r = a.getRegresion();
        if (r == null || a.getEvolucionSeg() == null) {
            return "Datos insuficientes: hacen falta al menos dos tests de 5 km en fechas distintas para valorar la tendencia.";
        }
        String base = switch (r.tendencia()) {
            case "mejora" -> "Tendencia de mejora: la marca baja de media "
                    + Formato.num(Math.abs(r.b()), 1) + " s por semana.";
            case "empeora" -> "Tendencia de empeoramiento: la marca sube de media "
                    + Formato.num(r.b(), 1) + " s por semana.";
            default -> "Estabilidad: la marca apenas varía (menos de "
                    + Formato.num(ResultadoRegresion.UMBRAL_ESTABLE, 0) + " s por semana).";
        };
        if (r.esPocoFiable()) base += " Con solo dos tests esta tendencia es muy poco fiable.";
        return base;
    }

    /** Comentarios de la sección de interpretación (marca, carga y variabilidad). */
    public static List<String> interpretacion(AnalisisDeportista a) {
        List<String> p = new ArrayList<>();
        ResultadoRegresion r = a.getRegresion();

        // --- Marca
        if (a.getEvolucionSeg() == null) {
            p.add("Marca: no hay tests de 5 km en el periodo, por lo que no se puede valorar la evolución.");
        } else if (r == null) {
            p.add("Marca: solo hay un test (o todos el mismo día). Se necesita al menos otro test en una fecha "
                    + "distinta para estimar una tendencia.");
        } else {
            int ev = a.getEvolucionSeg();
            String texto = "Marca: respecto al primer test del periodo, el último resultado es "
                    + (ev < 0 ? Math.abs(ev) + " s más rápido" : ev > 0 ? ev + " s más lento" : "idéntico")
                    + ". La recta de regresión tiene una pendiente de " + Formato.num(r.b(), 2) + " s/semana";
            if (r.r2() == null) {
                texto += " y todas las marcas son iguales, por lo que el R² no está definido.";
            } else if (r.esPocoFiable()) {
                texto += "; con solo dos tests la recta pasa exactamente por ambos puntos y el R² no es informativo.";
            } else {
                texto += " y un R² de " + Formato.num(r.r2(), 2) + ", lo que indica un ajuste "
                        + (r.r2() >= 0.7 ? "bueno" : r.r2() >= 0.4 ? "moderado" : "débil")
                        + " de la recta a los resultados.";
            }
            texto += " La estimación para la semana siguiente (" + Formato.marca(r.prediccion())
                    + ") es una extrapolación, no una garantía de rendimiento.";
            p.add(texto);
        }

        // --- Carga
        StringBuilder carga = new StringBuilder("Carga: ");
        if (a.getCargaSemanalMedia() == null) {
            carga.append("no hay semanas completas en el periodo para calcular la carga semanal media.");
        } else {
            carga.append("la carga semanal media fue de ").append(Formato.num(a.getCargaSemanalMedia(), 0)).append(" UA");
            if (a.getCambioCargaPct() != null) {
                double c = a.getCambioCargaPct();
                String pct = Formato.num(Math.abs(c), 1) + " %";
                if (Math.abs(c) < 5) {
                    carga.append(" y se mantuvo estable entre la primera y la segunda mitad del periodo (variación del ")
                         .append(pct).append(")");
                } else {
                    carga.append(c > 0 ? " y aumentó un " : " y disminuyó un ").append(pct)
                         .append(" entre la primera y la segunda mitad del periodo");
                }
            }
            carga.append(". ");
        }
        ResultadoCorrelacion corr = a.getCorrelacion();
        if (corr.r() == null) {
            carga.append("No hay suficientes semanas con test (mínimo 3) para calcular la correlación entre carga y marca.");
        } else {
            carga.append("La correlación entre la carga semanal y la marca es ").append(corr.fuerza())
                 .append(" (r = ").append(Formato.num(corr.r(), 2)).append(", ").append(corr.n()).append(" semanas). ")
                 .append("Correlación no implica causalidad: con estos datos no se puede afirmar que la carga explique "
                         + "por sí sola los cambios en la marca.");
        }
        p.add(carga.toString());

        // --- Variabilidad
        ResumenEstadistico est = a.getEstCargaSemanal();
        if (est != null && est.cv() != null) {
            double cv = est.cv();
            p.add("Variabilidad: el coeficiente de variación de la carga semanal es del " + Formato.num(cv, 1)
                    + " %, una variabilidad " + (cv < 15 ? "baja" : cv < 30 ? "moderada" : "alta")
                    + " entre semanas." + monotoniaAlta(a));
        } else {
            p.add("Variabilidad: no hay datos suficientes para calcular la variabilidad de la carga semanal.");
        }
        return p;
    }

    private static String monotoniaAlta(AnalisisDeportista a) {
        long altas = a.getSemanas().stream().filter(s -> s.getMonotonia() != null && s.getMonotonia() > 2).count();
        if (altas == 0) return "";
        return " En " + altas + (altas == 1 ? " semana" : " semanas")
                + " la monotonía supera 2, es decir, las cargas diarias fueron muy parecidas entre sí.";
    }

    public static List<String> limitaciones() {
        return List.of(
                "La carga sesión-RPE depende de una percepción subjetiva del esfuerzo.",
                "La media móvil, la monotonía y la tensión son modelos simplificados de seguimiento, no diagnósticos de fatiga.",
                "Con pocos tests, la recta de regresión y el R² son muy sensibles a un único resultado.",
                "La estimación de la marca futura es una extrapolación lineal y no tiene en cuenta factores como "
                        + "el descanso, la meteorología o el recorrido.",
                "Estos indicadores son herramientas didácticas: no sustituyen la valoración de un entrenador "
                        + "ni de un profesional sanitario.");
    }
}
