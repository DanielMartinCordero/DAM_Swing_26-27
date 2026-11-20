package com.club.rendimiento.ui;

import com.club.rendimiento.datos.DatosPrueba;
import com.club.rendimiento.datos.RepositorioDatos;
import com.club.rendimiento.modelo.Club;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;

/**
 * Ventana principal con una pestaña por apartado del enunciado.
 */
public class VentanaPrincipal extends JFrame {

    private final Club club;
    private final RepositorioDatos repositorio;
    private final List<Refrescable> paneles = new ArrayList<>();

    public VentanaPrincipal(Club club, RepositorioDatos repositorio) {
        super("Centro de Rendimiento Deportivo - " + club.getNombre());
        this.club = club;
        this.repositorio = repositorio;

        JTabbedPane pestanas = new JTabbedPane();
        PanelDeportistas pDeportistas = new PanelDeportistas(club, this::datosModificados);
        PanelEntrenamientos pEntrenamientos = new PanelEntrenamientos(club, this::datosModificados);
        PanelPruebas pPruebas = new PanelPruebas(club, this::datosModificados);
        PanelAnalisis pAnalisis = new PanelAnalisis(club);
        PanelExcel pExcel = new PanelExcel(club);
        PanelInformePDF pInforme = new PanelInformePDF(club);
        pestanas.addTab("Deportistas", pDeportistas);
        pestanas.addTab("Entrenamientos", pEntrenamientos);
        pestanas.addTab("Pruebas 5 km", pPruebas);
        pestanas.addTab("Análisis", pAnalisis);
        pestanas.addTab("Exportar Excel", pExcel);
        pestanas.addTab("Informe PDF", pInforme);
        paneles.addAll(List.of(pDeportistas, pEntrenamientos, pPruebas, pAnalisis, pExcel, pInforme));
        add(pestanas);

        setJMenuBar(menu());
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });
        setSize(1150, 760);
        setLocationRelativeTo(null);
    }

    private JMenuBar menu() {
        JMenuBar barra = new JMenuBar();
        JMenu archivo = new JMenu("Archivo");
        JMenuItem guardar = new JMenuItem("Guardar datos");
        guardar.addActionListener(e -> {
            if (guardar()) UtilUI.info(this, "Datos guardados en " + repositorio.getArchivo().getAbsolutePath());
        });
        JMenuItem prueba = new JMenuItem("Cargar datos de prueba");
        prueba.addActionListener(e -> cargarDatosPrueba());
        JMenuItem salir = new JMenuItem("Salir");
        salir.addActionListener(e -> salir());
        archivo.add(guardar);
        archivo.add(prueba);
        archivo.addSeparator();
        archivo.add(salir);
        barra.add(archivo);
        return barra;
    }

    /** Se llama tras cualquier alta, modificación o baja: guarda y refresca todas las pestañas. */
    private void datosModificados() {
        guardar();
        for (Refrescable p : paneles) p.refrescar();
    }

    private boolean guardar() {
        try {
            repositorio.guardar(club);
            return true;
        } catch (IOException e) {
            UtilUI.error(this, "No se pudieron guardar los datos: " + e.getMessage());
            return false;
        }
    }

    private void cargarDatosPrueba() {
        if (!UtilUI.confirmar(this, "Se sustituirán los datos actuales por los datos de prueba. ¿Continuar?")) return;
        Club nuevo = DatosPrueba.crear();
        try {
            repositorio.guardar(nuevo);
        } catch (IOException e) {
            UtilUI.error(this, "No se pudieron guardar los datos de prueba: " + e.getMessage());
        }
        dispose();
        new VentanaPrincipal(nuevo, repositorio).setVisible(true);
    }

    private void salir() {
        guardar();
        dispose();
        System.exit(0);
    }
}
