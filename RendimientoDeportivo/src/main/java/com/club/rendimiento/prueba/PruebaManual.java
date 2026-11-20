package com.club.rendimiento.prueba;

import com.club.rendimiento.calculo.CalculadoraIndicadores;
import com.club.rendimiento.calculo.Estadistica;
import com.club.rendimiento.calculo.ResultadoRegresion;
import com.club.rendimiento.calculo.SemanaEntrenamiento;
import com.club.rendimiento.modelo.Entrenamiento;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Casos de prueba calculados a mano para verificar los resultados de Java.
 * Ejecutar como aplicación (main). Cada línea muestra OK o ERROR.
 *
 * Desarrollo manual:
 *
 * 1) Carga: 50 min × RPE 7 = 350 UA.
 *
 * 2) Semana con sesiones lunes 60×5=300, miércoles 45×7=315, viernes 30×4=120.
 *    Cargas diarias: [300, 0, 315, 0, 120, 0, 0]  -> carga semanal 735, media 105.
 *    Desviaciones al cuadrado: 195²=38025, 4 días × 105²=44100, 210²=44100, 15²=225 -> suma 126450.
 *    Varianza = 126450/7 = 18064,29 -> σ = 134,403.  Monotonía = 105/134,403 = 0,7812.
 *    Tensión = 735 × 0,7812 = 574,2.
 *
 * 3) Media móvil con cargas semanales 300, 600, 900 -> MM(3.ª semana) = 1800/3 = 600.
 *
 * 4) Regresión con x = 0,1,2,3 semanas e y = 1200,1190,1185,1170 s:
 *    n=4, Σx=6, Σy=4745, Σxy=7070, Σx²=14.
 *    b = (4·7070 − 6·4745)/(4·14 − 36) = −190/20 = −9,5 s/semana.
 *    a = 1186,25 − (−9,5)(1,5) = 1200,5.
 *    Ajustados: 1200,5 1191 1181,5 1172 -> SSres = 0,25+1+12,25+4 = 17,5.
 *    SStot = 13,75²+3,75²+1,25²+16,25² = 468,75 -> R² = 1 − 17,5/468,75 = 0,9627.
 *    Predicción x=4: 1200,5 − 38 = 1162,5 s.
 *
 * 5) Pearson con x = 1,2,3 e y = 2,4,5: Σdxdy = 3, Σdx² = 2, Σdy² = 4,6667 -> r = 3/√9,3333 = 0,9820.
 *
 * 6) Serie 2,4,4,4,5,5,7,9: media 5, mediana 4,5, σ poblacional 2, CV 40 %.
 */
public class PruebaManual {

    private static int fallos = 0;

    public static void main(String[] args) {
        comprobar("Carga 50 min × RPE 7", 350, CalculadoraIndicadores.cargaSesion(50, 7));

        LocalDate lunes = LocalDate.of(2026, 9, 7);
        List<Entrenamiento> s = new ArrayList<>();
        s.add(new Entrenamiento(lunes, "T", "Rodaje", 60, 12, 140, 5));
        s.add(new Entrenamiento(lunes.plusDays(2), "T", "Series", 45, 10, 165, 7));
        s.add(new Entrenamiento(lunes.plusDays(4), "T", "Rodaje", 30, 6, 135, 4));
        SemanaEntrenamiento semana = CalculadoraIndicadores.resumenSemanal(s, lunes, lunes.plusDays(6)).get(0);
        comprobar("Carga semanal", 735, semana.getCarga());
        comprobar("Monotonía", 0.7812, semana.getMonotonia());
        comprobar("Tensión", 574.2, semana.getTension());
        comprobar("Monotonía semana sin sesiones (σ=0) -> no definida", true,
                CalculadoraIndicadores.monotonia(new double[7]) == null);

        List<Entrenamiento> tres = new ArrayList<>();
        tres.add(new Entrenamiento(lunes, "T", "Rodaje", 60, 12, 140, 5));                 // 300
        tres.add(new Entrenamiento(lunes.plusWeeks(1), "T", "Rodaje", 100, 20, 140, 6));   // 600
        tres.add(new Entrenamiento(lunes.plusWeeks(2), "T", "Rodaje", 100, 20, 140, 9));   // 900
        List<SemanaEntrenamiento> semanas = CalculadoraIndicadores.resumenSemanal(tres, lunes, lunes.plusDays(20));
        comprobar("MM semana 1 -> datos insuficientes", true, semanas.get(0).getMediaMovil() == null);
        comprobar("MM semana 3", 600, semanas.get(2).getMediaMovil());

        ResultadoRegresion r = CalculadoraIndicadores.regresion(new double[]{0, 1, 2, 3},
                new double[]{1200, 1190, 1185, 1170});
        comprobar("Regresión b", -9.5, r.b());
        comprobar("Regresión a", 1200.5, r.a());
        comprobar("Regresión R²", 0.9627, r.r2());
        comprobar("Predicción siguiente semana", 1162.5, r.prediccion());
        comprobar("Regresión con un solo día -> null", true,
                CalculadoraIndicadores.regresion(new double[]{0, 0}, new double[]{1200, 1190}) == null);

        comprobar("Pearson", 0.9820, CalculadoraIndicadores.pearson(new double[]{1, 2, 3}, new double[]{2, 4, 5}));
        comprobar("Pearson con 2 pares -> null", true,
                CalculadoraIndicadores.pearson(new double[]{1, 2}, new double[]{3, 4}) == null);

        List<Double> serie = List.of(2.0, 4.0, 4.0, 4.0, 5.0, 5.0, 7.0, 9.0);
        comprobar("Media", 5, Estadistica.media(serie));
        comprobar("Mediana", 4.5, Estadistica.mediana(serie));
        comprobar("Desviación típica", 2, Estadistica.desviacionTipica(serie));
        comprobar("CV (%)", 40, Estadistica.coeficienteVariacion(serie));
        comprobar("CV con media 0 -> no definido", true,
                Estadistica.coeficienteVariacion(List.of(0.0, 0.0)) == null);

        System.out.println(fallos == 0 ? "\nTodas las pruebas son correctas." : "\nPruebas fallidas: " + fallos);
    }

    private static void comprobar(String nombre, double esperado, Double obtenido) {
        boolean ok = obtenido != null && Math.abs(esperado - obtenido) < 0.01;
        if (!ok) fallos++;
        System.out.printf("%-55s esperado=%-10s obtenido=%-12s %s%n", nombre, esperado,
                obtenido == null ? "null" : String.format("%.4f", obtenido), ok ? "OK" : "ERROR");
    }

    private static void comprobar(String nombre, boolean esperado, boolean obtenido) {
        if (esperado != obtenido) fallos++;
        System.out.printf("%-55s %s%n", nombre, esperado == obtenido ? "OK" : "ERROR");
    }
}
