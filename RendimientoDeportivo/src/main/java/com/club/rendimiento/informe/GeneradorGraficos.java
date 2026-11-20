package com.club.rendimiento.informe;

import com.club.rendimiento.calculo.CalculadoraIndicadores;
import com.club.rendimiento.calculo.ResultadoRegresion;
import com.club.rendimiento.calculo.SemanaEntrenamiento;
import com.club.rendimiento.modelo.PruebaRendimiento;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.DatasetRenderingOrder;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

/**
 * Crea los gráficos del informe como imágenes PNG (JFreeChart) a partir de datos ya calculados.
 * Se generan a 1100 x 600 px y en el PDF se dibujan a unos 495 pt de ancho (~160 ppp): legibles al imprimir.
 */
public class GeneradorGraficos {

    public static final int ANCHO = 1100;
    public static final int ALTO = 600;

    private static final Color AZUL = new Color(11, 61, 145);
    private static final Color NARANJA = new Color(232, 106, 26);
    private static final Color REJILLA = new Color(220, 220, 220);

    public File graficoCargaSemanal(List<SemanaEntrenamiento> semanas, File destino) throws IOException {
        DefaultCategoryDataset barras = new DefaultCategoryDataset();
        DefaultCategoryDataset mediaMovil = new DefaultCategoryDataset();
        for (SemanaEntrenamiento s : semanas) {
            String etiqueta = s.getEtiqueta() + (s.isCompleta() ? "" : "*");
            barras.addValue(s.getCarga(), "Carga semanal (UA)", etiqueta);
            mediaMovil.addValue(s.getMediaMovil(), "Media móvil 3 semanas", etiqueta);   // null = hueco
        }

        JFreeChart barChart = ChartFactory.createBarChart(
                "Carga semanal",          // Título del gráfico
                "Semana (lunes)",         // Etiqueta del eje X
                "Carga (UA)",             // Etiqueta del eje Y
                barras                    // Conjunto de datos
        );
        CategoryPlot plot = barChart.getCategoryPlot();
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);
        renderer.setSeriesPaint(0, AZUL);
        renderer.setMaximumBarWidth(0.08);

        // Segunda serie (línea) sobre el mismo eje
        plot.setDataset(1, mediaMovil);
        LineAndShapeRenderer linea = new LineAndShapeRenderer(true, true);
        linea.setSeriesPaint(0, NARANJA);
        linea.setSeriesStroke(0, new BasicStroke(3f));
        plot.setRenderer(1, linea);
        plot.setDatasetRenderingOrder(DatasetRenderingOrder.FORWARD);
        plot.getDomainAxis().setCategoryLabelPositions(
                semanas.size() > 12 ? CategoryLabelPositions.UP_45 : CategoryLabelPositions.STANDARD);
        estilo(barChart);
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(REJILLA);

        ChartUtils.saveChartAsPNG(destino, barChart, ANCHO, ALTO);
        return destino;
    }

    public File graficoMarcas(List<PruebaRendimiento> pruebas, ResultadoRegresion regresion, File destino)
            throws IOException {
        LocalDate primera = pruebas.get(0).getFecha();
        XYSeries reales = new XYSeries("Marca real (s)");
        double xMax = 0;
        for (PruebaRendimiento p : pruebas) {
            double x = CalculadoraIndicadores.semanasDesde(primera, p.getFecha());
            reales.add(x, p.getMarcaSeg());
            xMax = Math.max(xMax, x);
        }
        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(reales);
        if (regresion != null) {
            XYSeries recta = new XYSeries("Recta de regresión");
            recta.add(0, regresion.estimar(0));
            recta.add(xMax, regresion.estimar(xMax));
            dataset.addSeries(recta);
        }

        JFreeChart chart = ChartFactory.createXYLineChart(
                "Evolución de la marca en 5 km",
                "Semanas desde el primer test",
                "Marca (segundos)",
                dataset);
        XYPlot plot = chart.getXYPlot();
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        renderer.setSeriesPaint(0, AZUL);
        renderer.setSeriesStroke(0, new BasicStroke(2f));
        renderer.setSeriesLinesVisible(0, true);
        renderer.setSeriesShapesVisible(0, true);
        renderer.setSeriesPaint(1, NARANJA);
        renderer.setSeriesStroke(1, new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                1f, new float[]{10f, 7f}, 0f));
        renderer.setSeriesLinesVisible(1, true);
        renderer.setSeriesShapesVisible(1, false);
        plot.setRenderer(renderer);
        NumberAxis ejeY = (NumberAxis) plot.getRangeAxis();
        ejeY.setAutoRangeIncludesZero(false);
        estilo(chart);
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(REJILLA);
        plot.setDomainGridlinePaint(REJILLA);

        ChartUtils.saveChartAsPNG(destino, chart, ANCHO, ALTO);
        return destino;
    }

    private void estilo(JFreeChart chart) {
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 26));
        chart.getTitle().setPaint(AZUL);
        if (chart.getLegend() != null) {
            chart.getLegend().setItemFont(new Font("SansSerif", Font.PLAIN, 18));
        }
        Font ejes = new Font("SansSerif", Font.PLAIN, 17);
        Font titulosEjes = new Font("SansSerif", Font.BOLD, 18);
        if (chart.getPlot() instanceof CategoryPlot cp) {
            cp.getDomainAxis().setTickLabelFont(ejes);
            cp.getDomainAxis().setLabelFont(titulosEjes);
            cp.getRangeAxis().setTickLabelFont(ejes);
            cp.getRangeAxis().setLabelFont(titulosEjes);
        } else if (chart.getPlot() instanceof XYPlot xp) {
            xp.getDomainAxis().setTickLabelFont(ejes);
            xp.getDomainAxis().setLabelFont(titulosEjes);
            xp.getRangeAxis().setTickLabelFont(ejes);
            xp.getRangeAxis().setLabelFont(titulosEjes);
        }
    }
}
