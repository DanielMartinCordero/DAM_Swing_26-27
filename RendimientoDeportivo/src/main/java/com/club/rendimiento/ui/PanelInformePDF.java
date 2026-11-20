package com.club.rendimiento.ui;

import com.club.rendimiento.informe.ServicioInforme;
import com.club.rendimiento.modelo.Club;
import com.club.rendimiento.modelo.DatosInvalidosException;
import com.club.rendimiento.modelo.Deportista;
import java.awt.BorderLayout;
import java.awt.Font;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * "VentanaInforme" de la segunda parte: selección de deportista, periodo y destino del informe PDF.
 */
public class PanelInformePDF extends JPanel implements Refrescable {

    private final Club club;
    private final ServicioInforme servicio;
    private final SelectorPeriodo selector;
    private final JButton btnGenerar = new JButton("Generar PDF...");
    private final JTextArea txtEstado = new JTextArea();

    public PanelInformePDF(Club club) {
        super(new BorderLayout(8, 8));
        this.club = club;
        this.servicio = new ServicioInforme(club);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        selector = new SelectorPeriodo(club, true);
        JButton btnComprobar = new JButton("Comprobar datos");
        btnComprobar.addActionListener(e -> comprobar());
        btnGenerar.addActionListener(e -> generar());
        selector.add(btnComprobar);
        selector.add(btnGenerar);
        add(selector, BorderLayout.NORTH);

        txtEstado.setEditable(false);
        txtEstado.setLineWrap(true);
        txtEstado.setWrapStyleWord(true);
        txtEstado.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        txtEstado.setText("Selecciona un deportista y un periodo, comprueba los datos y genera el informe.\n"
                + "El informe incluye portada, resumen, tabla semanal, histórico de tests con gráficos e interpretación.");
        add(new JScrollPane(txtEstado), BorderLayout.CENTER);
    }

    @Override
    public void refrescar() {
        selector.refrescar();
    }

    /** Devuelve los avisos, o null si hay errores que impiden generar el informe. */
    private List<String> comprobar() {
        try {
            Deportista d = selector.getDeportista();
            List<String> avisos = servicio.comprobar(d.getId(), selector.getDesde(), selector.getHasta());
            StringBuilder sb = new StringBuilder("Datos suficientes para generar el informe de " + d.getNombre() + ".\n");
            if (avisos.isEmpty()) sb.append("Sin avisos.");
            for (String a : avisos) sb.append("\nAviso: ").append(a);
            txtEstado.setText(sb.toString());
            return avisos;
        } catch (DatosInvalidosException ex) {
            txtEstado.setText("No se puede generar el informe:\n" + ex.getMessage());
            UtilUI.error(this, ex.getMessage());
            return null;
        }
    }

    private void generar() {
        List<String> avisos = comprobar();
        if (avisos == null) return;
        if (!avisos.isEmpty() && !UtilUI.confirmar(this, String.join("\n", avisos) + "\n\n¿Generar el informe igualmente?")) {
            return;
        }
        Deportista d;
        LocalDate desde, hasta;
        try {
            d = selector.getDeportista();
            desde = selector.getDesde();
            hasta = selector.getHasta();
        } catch (DatosInvalidosException ex) {
            UtilUI.error(this, ex.getMessage());
            return;
        }
        String nombre = "Informe_" + d.getId() + "_" + desde + "_" + hasta + ".pdf";
        JFileChooser fc = UtilUI.selectorGuardar("Guardar informe PDF", nombre);
        fc.setFileFilter(new FileNameExtensionFilter("Documento PDF (*.pdf)", "pdf"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File destino = ServicioInforme.conExtensionPdf(fc.getSelectedFile());
        if (!UtilUI.puedeEscribir(this, destino)) return;

        btnGenerar.setEnabled(false);
        txtEstado.append("\n\nGenerando informe...");
        new SwingWorker<File, Void>() {
            @Override
            protected File doInBackground() throws Exception {
                return servicio.generar(d.getId(), desde, hasta, destino);
            }

            @Override
            protected void done() {
                btnGenerar.setEnabled(true);
                try {
                    File f = get();
                    txtEstado.append("\nInforme creado: " + f.getAbsolutePath());
                    UtilUI.ofrecerAbrir(PanelInformePDF.this, f, "Informe PDF creado correctamente en:\n" + f.getAbsolutePath());
                } catch (InterruptedException | ExecutionException ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    txtEstado.append("\nError: " + causa.getMessage());
                    UtilUI.error(PanelInformePDF.this, "No se pudo generar el PDF:\n" + causa.getMessage()
                            + "\n\nComprueba que el archivo no esté abierto en otro programa y que la carpeta exista.");
                }
            }
        }.execute();
    }
}
