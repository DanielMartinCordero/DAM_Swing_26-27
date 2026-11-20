package com.club.rendimiento.ui;

import com.club.rendimiento.calculo.AnalisisDeportista;
import com.club.rendimiento.calculo.CalculadoraIndicadores;
import com.club.rendimiento.calculo.ComparativaDeportista;
import com.club.rendimiento.calculo.Interpretacion;
import com.club.rendimiento.calculo.ResultadoRegresion;
import com.club.rendimiento.calculo.ResumenEstadistico;
import com.club.rendimiento.calculo.SemanaEntrenamiento;
import com.club.rendimiento.modelo.Club;
import com.club.rendimiento.modelo.DatosInvalidosException;
import com.club.rendimiento.modelo.Deportista;
import com.club.rendimiento.util.Formato;
import java.awt.BorderLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

/**
 * Selección de deportista y periodo, cálculo de indicadores y comparativa entre deportistas.
 */
public class PanelAnalisis extends JPanel implements Refrescable {

    private final Club club;
    private final SelectorPeriodo selector;
    private final DefaultTableModel modeloSemanas = UtilUI.modeloNoEditable("Semana", "Completa", "Sesiones",
            "Km", "Minutos", "Carga (UA)", "Media móvil 3 sem.", "Monotonía", "Tensión");
    private final DefaultTableModel modeloComparativa = UtilUI.modeloNoEditable("Pos.", "Deportista",
            "Mejor marca", "Evolución vs 1.er test", "Km semanales medios", "Carga semanal media (UA)", "Puntuación");
    private final JTextArea txtIndicadores = new JTextArea();

    public PanelAnalisis(Club club) {
        super(new BorderLayout(8, 8));
        this.club = club;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        selector = new SelectorPeriodo(club, true);
        JButton btnCalcular = new JButton("Calcular");
        btnCalcular.addActionListener(e -> calcular());
        selector.add(btnCalcular);
        add(selector, BorderLayout.NORTH);

        txtIndicadores.setEditable(false);
        txtIndicadores.setLineWrap(true);
        txtIndicadores.setWrapStyleWord(true);
        txtIndicadores.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Semanas", new JScrollPane(new JTable(modeloSemanas)));
        pestanas.addTab("Indicadores e interpretación", new JScrollPane(txtIndicadores));
        pestanas.addTab("Comparativa de deportistas", new JScrollPane(new JTable(modeloComparativa)));
        add(pestanas, BorderLayout.CENTER);
    }

    @Override
    public void refrescar() {
        selector.refrescar();
    }

    private void calcular() {
        try {
            Deportista d = selector.getDeportista();
            LocalDate desde = selector.getDesde();
            LocalDate hasta = selector.getHasta();
            AnalisisDeportista a = CalculadoraIndicadores.analizar(club, d, desde, hasta);
            if (a.getNumSesiones() == 0 && a.getPruebas().isEmpty()) {
                UtilUI.info(this, "No hay sesiones ni pruebas de " + d.getNombre() + " en ese periodo.");
            }
            mostrarSemanas(a);
            txtIndicadores.setText(textoIndicadores(a));
            txtIndicadores.setCaretPosition(0);
            mostrarComparativa(CalculadoraIndicadores.comparar(club, desde, hasta));
        } catch (DatosInvalidosException ex) {
            UtilUI.error(this, ex.getMessage());
        }
    }

    private void mostrarSemanas(AnalisisDeportista a) {
        modeloSemanas.setRowCount(0);
        for (SemanaEntrenamiento s : a.getSemanas()) {
            String mono, tension;
            if (!s.isCompleta()) {
                mono = "semana incompleta";
                tension = "-";
            } else if (s.getMonotonia() == null) {
                mono = "no definida (σ = 0)";
                tension = "-";
            } else {
                mono = Formato.num(s.getMonotonia(), 2);
                tension = Formato.num(s.getTension(), 0);
            }
            modeloSemanas.addRow(new Object[]{s.getRango(), s.isCompleta() ? "Sí" : "No", s.getSesiones(),
                    Formato.num(s.getKm(), 1), s.getMinutos(), Formato.num(s.getCarga(), 0),
                    Formato.num(s.getMediaMovil(), 0, "datos insuficientes"), mono, tension});
        }
    }

    private void mostrarComparativa(List<ComparativaDeportista> filas) {
        modeloComparativa.setRowCount(0);
        int pos = 1;
        for (ComparativaDeportista c : filas) {
            modeloComparativa.addRow(new Object[]{pos++, c.deportista().getNombre(),
                    c.mejorMarca() == null ? "-" : Formato.marca(c.mejorMarca()),
                    c.evolucionSeg() == null ? "-" : Formato.diferencia(c.evolucionSeg()),
                    Formato.num(c.kmSemanalesMedios(), 1, "-"),
                    Formato.num(c.cargaSemanalMedia(), 0, "-"),
                    Formato.num(c.puntuacion(), 1, "-")});
        }
    }

    private String textoIndicadores(AnalisisDeportista a) {
        StringBuilder sb = new StringBuilder();
        sb.append("RESUMEN\n").append(Interpretacion.resumen(a)).append("\n\n");
        sb.append("Semanas completas en el periodo: ").append(a.getSemanasCompletas()).append("\n");
        sb.append("Km semanales medios: ").append(Formato.num(a.getKmSemanalesMedios(), 1, "-")).append("\n");
        sb.append("Carga semanal media: ").append(Formato.num(a.getCargaSemanalMedia(), 0, "-")).append(" UA\n\n");

        sb.append("ESTADÍSTICA DESCRIPTIVA (desviación típica poblacional)\n");
        sb.append(lineaEstadistica("Carga semanal (UA)", a.getEstCargaSemanal(), 0));
        sb.append(lineaEstadistica("Distancia por sesión (km)", a.getEstDistanciaSesion(), 2)).append("\n");

        sb.append("REGRESIÓN LINEAL DE LA MARCA (x = semanas desde el 1.er test, y = segundos)\n");
        ResultadoRegresion r = a.getRegresion();
        if (r == null) {
            sb.append("  Datos insuficientes: se necesitan al menos 2 tests en fechas distintas.\n\n");
        } else {
            sb.append("  y = ").append(Formato.num(r.a(), 2)).append(" + (").append(Formato.num(r.b(), 3)).append(")·x\n");
            sb.append("  R² = ").append(Formato.num(r.r2(), 3, "no definido")).append(r.esPocoFiable() ? "  (solo 2 tests)" : "").append("\n");
            sb.append("  Tendencia: ").append(r.tendencia()).append("\n");
            sb.append("  Estimación próxima semana: ").append(Formato.marca(r.prediccion()))
              .append(" (extrapolación, no garantía)\n\n");
        }
        sb.append("CORRELACIÓN DE PEARSON (carga semanal - marca)\n");
        sb.append("  r = ").append(Formato.num(a.getCorrelacion().r(), 3, "no calculable"))
          .append("  (").append(a.getCorrelacion().n()).append(" pares, ").append(a.getCorrelacion().fuerza()).append(")\n\n");

        sb.append("CONCLUSIÓN\n").append(Interpretacion.resumenEjecutivo(a)).append("\n\n");
        sb.append("INTERPRETACIÓN\n");
        for (String p : Interpretacion.interpretacion(a)) sb.append("- ").append(p).append("\n");
        sb.append("\nLIMITACIONES\n");
        for (String l : Interpretacion.limitaciones()) sb.append("- ").append(l).append("\n");
        return sb.toString();
    }

    private String lineaEstadistica(String nombre, ResumenEstadistico e, int dec) {
        if (e == null) return "  " + nombre + ": sin datos\n";
        return String.format("  %s: n=%d  media=%s  mediana=%s  mín=%s  máx=%s  σ=%s  CV=%s%n", nombre, e.n(),
                Formato.num(e.media(), dec), Formato.num(e.mediana(), dec), Formato.num(e.minimo(), dec),
                Formato.num(e.maximo(), dec), Formato.num(e.desviacion(), dec),
                e.cv() == null ? "no definido" : Formato.num(e.cv(), 1) + " %");
    }
}
