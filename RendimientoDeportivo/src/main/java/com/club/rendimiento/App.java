package com.club.rendimiento;

import com.club.rendimiento.util.Rutas;
import com.club.rendimiento.datos.DatosPrueba;
import com.club.rendimiento.datos.RepositorioDatos;
import com.club.rendimiento.modelo.Club;
import com.club.rendimiento.ui.UtilUI;
import com.club.rendimiento.ui.VentanaPrincipal;
import java.io.IOException;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada. Carga los datos guardados (datos_club.dat) o, si no existen, los datos de prueba.
 * Ejecutar con el directorio de trabajo en la raíz del proyecto (así lo hace NetBeans) para que
 * encuentre las carpetas fuentes/ e imagenes/.
 */
public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignorada) {
                // se usa el aspecto por defecto
            }
            RepositorioDatos repositorio = new RepositorioDatos(Rutas.archivo("datos_club.dat"));
            Club club = null;
            if (repositorio.existe()) {
                try {
                    club = repositorio.cargar();
                } catch (IOException e) {
                    UtilUI.error(null, "No se pudieron leer los datos guardados (" + e.getMessage()
                            + ").\nSe cargarán los datos de prueba.");
                }
            }
            if (club == null) {
                club = DatosPrueba.crear();
                try {
                    repositorio.guardar(club);
                } catch (IOException e) {
                    UtilUI.error(null, "No se pudieron guardar los datos: " + e.getMessage());
                }
            }
            new VentanaPrincipal(club, repositorio).setVisible(true);
        });
    }
}
