package com.club.rendimiento.ui;

import com.club.rendimiento.excel.GeneradorExcel;
import com.club.rendimiento.informe.ServicioInforme;
import com.club.rendimiento.modelo.Club;
import com.club.rendimiento.modelo.DatosInvalidosException;
import java.awt.BorderLayout;
import java.io.File;
import java.time.LocalDate;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Exportación del libro Excel (primera parte del proyecto).
 */
public class PanelExcel extends JPanel implements Refrescable {

    private final Club club;
    private final SelectorPeriodo selector;
    private final JButton btnExportar = new JButton("Exportar Excel...");

    public PanelExcel(Club club) {
        super(new BorderLayout(8, 8));
        this.club = club;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        selector = new SelectorPeriodo(club, false);
        btnExportar.addActionListener(e -> exportar());
        selector.add(btnExportar);
        add(selector, BorderLayout.NORTH);
        add(new JLabel("<html><body style='width:600px'>Genera un libro con las hojas <b>Resumen, Deportistas, "
                + "Entrenamientos, Análisis y Rendimiento</b>. Los indicadores de Análisis, Rendimiento y la comparativa "
                + "se calculan para el periodo elegido; Deportistas y Entrenamientos contienen el registro completo."
                + "</body></html>"), BorderLayout.CENTER);
    }

    @Override
    public void refrescar() {
        selector.refrescar();
    }

    private void exportar() {
        LocalDate desde, hasta;
        try {
            desde = selector.getDesde();
            hasta = selector.getHasta();
        } catch (DatosInvalidosException ex) {
            UtilUI.error(this, ex.getMessage());
            return;
        }
        if (club.getDeportistas().isEmpty()) {
            UtilUI.error(this, "No hay deportistas registrados.");
            return;
        }
        JFileChooser fc = UtilUI.selectorGuardar("Guardar libro Excel", "Informe_club.xlsx");
        fc.setFileFilter(new FileNameExtensionFilter("Libro de Excel (*.xlsx)", "xlsx"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File elegido = fc.getSelectedFile();
        File destino = elegido.getName().toLowerCase().endsWith(".xlsx")
                ? elegido : new File(elegido.getParentFile(), elegido.getName() + ".xlsx");
        if (!UtilUI.puedeEscribir(this, destino)) return;

        btnExportar.setEnabled(false);
        new SwingWorker<File, Void>() {
            @Override
            protected File doInBackground() throws Exception {
                new GeneradorExcel(club, desde, hasta, ServicioInforme.RUTA_LOGO).generar(destino);
                return destino;
            }

            @Override
            protected void done() {
                btnExportar.setEnabled(true);
                try {
                    File f = get();
                    UtilUI.ofrecerAbrir(PanelExcel.this, f, "Libro Excel creado correctamente en:\n" + f.getAbsolutePath());
                } catch (InterruptedException | ExecutionException ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    UtilUI.error(PanelExcel.this, "No se pudo generar el Excel:\n" + causa.getMessage()
                            + "\n\nComprueba que el archivo no esté abierto en Excel y que la carpeta exista.");
                }
            }
        }.execute();
    }
}
