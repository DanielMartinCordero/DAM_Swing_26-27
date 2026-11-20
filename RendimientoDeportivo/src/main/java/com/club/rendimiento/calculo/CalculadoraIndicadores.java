package com.club.rendimiento.calculo;

import com.club.rendimiento.modelo.Club;
import com.club.rendimiento.modelo.Deportista;
import com.club.rendimiento.modelo.Entrenamiento;
import com.club.rendimiento.modelo.PruebaRendimiento;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Único lugar donde se implementan las fórmulas del proyecto.
 * La interfaz, el Excel y el PDF llaman a estos métodos y nunca recalculan por su cuenta.
 */
public final class CalculadoraIndicadores {

    /** Pesos de la puntuación compuesta (suman 1). */
    public static final double PESO_MEJOR_MARCA = 0.50;
    public static final double PESO_EVOLUCION = 0.30;
    public static final double PESO_KM = 0.10;
    public static final double PESO_CARGA = 0.10;

    private CalculadoraIndicadores() { }

    // ================================================================== 3.1 Carga

    /** Carga de sesión (método sesión-RPE) = duración (min) × RPE, en UA. */
    public static double cargaSesion(int duracionMin, int rpe) {
        return (double) duracionMin * rpe;
    }

    // ================================================================== 3.2 / 3.3 Semanas

    /**
     * Agrupa las sesiones por semanas (lunes a domingo) desde la semana de 'desde' hasta la de 'hasta'.
     * Las semanas sin sesiones aparecen con carga 0. Una semana es "completa" si sus 7 días están
     * dentro del periodo. Calcula además la media móvil de 3 semanas, la monotonía y la tensión.
     */
    public static List<SemanaEntrenamiento> resumenSemanal(List<Entrenamiento> sesiones,
                                                           LocalDate desde, LocalDate hasta) {
        List<SemanaEntrenamiento> semanas = new ArrayList<>();
        LocalDate lunes = desde.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        while (!lunes.isAfter(hasta)) {
            boolean completa = !lunes.isBefore(desde) && !lunes.plusDays(6).isAfter(hasta);
            semanas.add(new SemanaEntrenamiento(lunes, completa));
            lunes = lunes.plusWeeks(1);
        }
        LocalDate primerLunes = semanas.get(0).getLunes();
        for (Entrenamiento e : sesiones) {
            if (e.getFecha().isBefore(desde) || e.getFecha().isAfter(hasta)) continue;
            int indice = (int) (ChronoUnit.DAYS.between(primerLunes, e.getFecha()) / 7);
            int dia = e.getFecha().getDayOfWeek().getValue() - 1;   // lunes = 0
            semanas.get(indice).sumarSesion(dia, e.getCarga(), e.getDistanciaKm(), e.getDuracionMin());
        }
        for (int i = 0; i < semanas.size(); i++) {
            SemanaEntrenamiento s = semanas.get(i);
            s.setMediaMovil(mediaMovil(semanas, i));
            if (s.isCompleta()) {
                Double mono = monotonia(s.getCargaDiaria());
                s.setMonotonia(mono);
                s.setTension(mono == null ? null : tension(s.getCarga(), mono));
            }
        }
        return semanas;
    }

    /** MM(t) = [Carga(t) + Carga(t-1) + Carga(t-2)] / 3. Null si no hay tres semanas completas. */
    public static Double mediaMovil(List<SemanaEntrenamiento> semanas, int t) {
        if (t < 2) return null;
        for (int k = t - 2; k <= t; k++) {
            if (!semanas.get(k).isCompleta()) return null;
        }
        return (semanas.get(t).getCarga() + semanas.get(t - 1).getCarga() + semanas.get(t - 2).getCarga()) / 3.0;
    }

    /**
     * Monotonía = media de la carga diaria / desviación típica diaria (7 días, descansos = 0).
     * Si la desviación es 0 (todos los días iguales, incluida una semana sin entrenar) el cociente
     * no está definido y se devuelve null.
     */
    public static Double monotonia(double[] cargaDiaria) {
        List<Double> dias = new ArrayList<>();
        for (double c : cargaDiaria) dias.add(c);
        double sd = Estadistica.desviacionTipica(dias);
        if (sd < 1e-9) return null;
        return Estadistica.media(dias) / sd;
    }

    /** Tensión semanal = carga semanal × monotonía. */
    public static double tension(double cargaSemanal, double monotonia) {
        return cargaSemanal * monotonia;
    }

    // ================================================================== 4.1 Regresión

    /** x de la regresión: semanas (con decimales) transcurridas desde el primer test. */
    public static double semanasDesde(LocalDate primerTest, LocalDate fecha) {
        return ChronoUnit.DAYS.between(primerTest, fecha) / 7.0;
    }

    /**
     * Ajuste por mínimos cuadrados de y = a + b·x.
     * b = [nΣxy − ΣxΣy] / [nΣx² − (Σx)²] ; a = media(y) − b·media(x) ; R² = 1 − SSres/SStot.
     * Devuelve null si hay menos de 2 pruebas o si todas son del mismo día (denominador 0).
     */
    public static ResultadoRegresion regresion(double[] x, double[] y) {
        int n = x.length;
        if (n < 2 || y.length != n) return null;
        double sx = 0, sy = 0, sxy = 0, sx2 = 0;
        for (int i = 0; i < n; i++) {
            sx += x[i];
            sy += y[i];
            sxy += x[i] * y[i];
            sx2 += x[i] * x[i];
        }
        double denominador = n * sx2 - sx * sx;
        if (Math.abs(denominador) < 1e-12) return null;
        double b = (n * sxy - sx * sy) / denominador;
        double a = sy / n - b * (sx / n);

        double mediaY = sy / n, ssTot = 0, ssRes = 0;
        for (int i = 0; i < n; i++) {
            double estimado = a + b * x[i];
            ssTot += (y[i] - mediaY) * (y[i] - mediaY);
            ssRes += (y[i] - estimado) * (y[i] - estimado);
        }
        Double r2 = ssTot < 1e-12 ? null : 1 - ssRes / ssTot;
        double xUltimo = x[0];
        for (double v : x) xUltimo = Math.max(xUltimo, v);
        double prediccion = a + b * (xUltimo + 1);
        return new ResultadoRegresion(n, a, b, r2, xUltimo, prediccion);
    }

    public static ResultadoRegresion regresionMarcas(List<PruebaRendimiento> pruebas) {
        if (pruebas.size() < 2) return null;
        LocalDate primera = pruebas.get(0).getFecha();
        double[] x = new double[pruebas.size()];
        double[] y = new double[pruebas.size()];
        for (int i = 0; i < pruebas.size(); i++) {
            x[i] = semanasDesde(primera, pruebas.get(i).getFecha());
            y[i] = pruebas.get(i).getMarcaSeg();
        }
        return regresion(x, y);
    }

    // ================================================================== 4.2 Pearson

    /**
     * r = Σ[(xi − mx)(yi − my)] / sqrt[Σ(xi − mx)² · Σ(yi − my)²].
     * Null si hay menos de 3 pares (con 2 siempre sale ±1) o si alguna serie no varía.
     */
    public static Double pearson(double[] x, double[] y) {
        int n = x.length;
        if (n < 3 || y.length != n) return null;
        double mx = 0, my = 0;
        for (int i = 0; i < n; i++) {
            mx += x[i];
            my += y[i];
        }
        mx /= n;
        my /= n;
        double num = 0, dx2 = 0, dy2 = 0;
        for (int i = 0; i < n; i++) {
            num += (x[i] - mx) * (y[i] - my);
            dx2 += (x[i] - mx) * (x[i] - mx);
            dy2 += (y[i] - my) * (y[i] - my);
        }
        double den = Math.sqrt(dx2 * dy2);
        if (den < 1e-12) return null;
        return num / den;
    }

    /** Empareja cada test con la carga de la semana en la que se hizo y calcula Pearson. */
    public static ResultadoCorrelacion correlacionCargaMarca(List<SemanaEntrenamiento> semanas,
                                                             List<PruebaRendimiento> pruebas) {
        List<double[]> pares = new ArrayList<>();
        for (PruebaRendimiento p : pruebas) {
            LocalDate lunes = p.getFecha().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            for (SemanaEntrenamiento s : semanas) {
                if (s.getLunes().equals(lunes)) {
                    pares.add(new double[]{s.getCarga(), p.getMarcaSeg()});
                }
            }
        }
        double[] x = new double[pares.size()];
        double[] y = new double[pares.size()];
        for (int i = 0; i < pares.size(); i++) {
            x[i] = pares.get(i)[0];
            y[i] = pares.get(i)[1];
        }
        return new ResultadoCorrelacion(pares.size(), pearson(x, y));
    }

    // ================================================================== Análisis completo

    public static AnalisisDeportista analizar(Club club, Deportista d, LocalDate desde, LocalDate hasta) {
        AnalisisDeportista a = new AnalisisDeportista();
        a.deportista = d;
        a.desde = desde;
        a.hasta = hasta;
        a.sesiones = club.entrenamientosDe(d.getId(), desde, hasta);
        a.pruebas = club.pruebasDe(d.getId(), desde, hasta);
        a.semanas = resumenSemanal(a.sesiones, desde, hasta);

        a.numSesiones = a.sesiones.size();
        for (Entrenamiento e : a.sesiones) {
            a.kmTotales += e.getDistanciaKm();
            a.minutosTotales += e.getDuracionMin();
            a.cargaTotal += e.getCarga();
        }

        List<SemanaEntrenamiento> completas = a.semanas.stream()
                .filter(SemanaEntrenamiento::isCompleta).collect(Collectors.toList());
        a.semanasCompletas = completas.size();
        List<Double> cargasSemanales = completas.stream().map(SemanaEntrenamiento::getCarga).collect(Collectors.toList());
        List<Double> kmSemanales = completas.stream().map(SemanaEntrenamiento::getKm).collect(Collectors.toList());
        List<Double> distancias = a.sesiones.stream().map(Entrenamiento::getDistanciaKm)
                .filter(km -> km > 0).collect(Collectors.toList());

        a.estCargaSemanal = ResumenEstadistico.de(cargasSemanales);
        a.estDistanciaSesion = ResumenEstadistico.de(distancias);
        a.cargaSemanalMedia = cargasSemanales.isEmpty() ? null : Estadistica.media(cargasSemanales);
        a.kmSemanalesMedios = kmSemanales.isEmpty() ? null : Estadistica.media(kmSemanales);
        a.cambioCargaPct = cambioPorcentual(cargasSemanales);

        if (!a.pruebas.isEmpty()) {
            a.primeraMarca = a.pruebas.get(0).getMarcaSeg();
            a.ultimaMarca = a.pruebas.get(a.pruebas.size() - 1).getMarcaSeg();
            a.evolucionSeg = a.ultimaMarca - a.primeraMarca;
            a.mejorMarca = a.pruebas.stream().mapToInt(PruebaRendimiento::getMarcaSeg).min().getAsInt();
        }
        a.regresion = regresionMarcas(a.pruebas);
        a.correlacion = correlacionCargaMarca(a.semanas, a.pruebas);
        return a;
    }

    /** Variación (%) de la media de la segunda mitad de la serie respecto a la primera mitad. */
    public static Double cambioPorcentual(List<Double> serie) {
        if (serie.size() < 2) return null;
        int mitad = serie.size() / 2;
        double primera = Estadistica.media(serie.subList(0, mitad));
        double segunda = Estadistica.media(serie.subList(serie.size() - mitad, serie.size()));
        if (Math.abs(primera) < 1e-9) return null;
        return (segunda - primera) / primera * 100.0;
    }

    // ================================================================== 4.3 Comparativa

    /**
     * Compara a todos los deportistas en el periodo. Cada magnitud se normaliza a [0, 1] con min-max
     * entre los deportistas (invirtiendo las que son mejores cuanto más bajas: marca y evolución).
     * Si todos tienen el mismo valor, esa magnitud vale 0,5 para todos. La puntuación (0-100) solo
     * se calcula si el deportista tiene las cuatro magnitudes.
     */
    public static List<ComparativaDeportista> comparar(Club club, LocalDate desde, LocalDate hasta) {
        List<AnalisisDeportista> analisis = club.getDeportistas().stream()
                .map(d -> analizar(club, d, desde, hasta)).collect(Collectors.toList());

        List<ComparativaDeportista> filas = new ArrayList<>();
        for (AnalisisDeportista a : analisis) {
            Double puntuacion = null;
            if (a.mejorMarca != null && a.evolucionSeg != null
                    && a.kmSemanalesMedios != null && a.cargaSemanalMedia != null) {
                puntuacion = 100 * (
                        PESO_MEJOR_MARCA * normalizar(analisis, x -> toD(x.mejorMarca), toD(a.mejorMarca), true)
                        + PESO_EVOLUCION * normalizar(analisis, x -> toD(x.evolucionSeg), toD(a.evolucionSeg), true)
                        + PESO_KM * normalizar(analisis, x -> x.kmSemanalesMedios, a.kmSemanalesMedios, false)
                        + PESO_CARGA * normalizar(analisis, x -> x.cargaSemanalMedia, a.cargaSemanalMedia, false));
            }
            filas.add(new ComparativaDeportista(a.deportista, a.mejorMarca, a.evolucionSeg,
                    a.kmSemanalesMedios, a.cargaSemanalMedia, puntuacion));
        }
        filas.sort(Comparator.comparing(ComparativaDeportista::puntuacion,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return filas;
    }

    private static double normalizar(List<AnalisisDeportista> todos, Function<AnalisisDeportista, Double> campo,
                                     double valor, boolean menorEsMejor) {
        List<Double> valores = todos.stream().map(campo).filter(Objects::nonNull).collect(Collectors.toList());
        double min = Estadistica.minimo(valores), max = Estadistica.maximo(valores);
        if (max - min < 1e-9) return 0.5;
        double n = (valor - min) / (max - min);
        return menorEsMejor ? 1 - n : n;
    }

    private static Double toD(Integer i) {
        return i == null ? null : i.doubleValue();
    }
}
