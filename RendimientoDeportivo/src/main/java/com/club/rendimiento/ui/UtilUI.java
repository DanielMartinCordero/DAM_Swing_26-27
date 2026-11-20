package com.club.rendimiento.ui;

import com.club.rendimiento.modelo.DatosInvalidosException;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Utilidades comunes de la interfaz: lectura validada de campos, mensajes y tablas.
 */
public final class UtilUI {

    /** Formato estricto: rechaza fechas imposibles como 31/02/2026. */
    public static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private UtilUI() { }

    public static LocalDate leerFecha(JTextField campo, String nombre) throws DatosInvalidosException {
        try {
            return LocalDate.parse(campo.getText().trim(), FECHA);
        } catch (DateTimeParseException e) {
            throw new DatosInvalidosException(nombre + ": fecha no válida, usa el formato dd/mm/aaaa.");
        }
    }

    public static String textoFecha(LocalDate f) {
        return f == null ? "" : f.format(FECHA);
    }

    public static int leerEntero(JTextField campo, String nombre) throws DatosInvalidosException {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new DatosInvalidosException(nombre + ": debe ser un número entero.");
        }
    }

    /** Admite coma o punto decimal. */
    public static double leerDecimal(JTextField campo, String nombre) throws DatosInvalidosException {
        try {
            return Double.parseDouble(campo.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new DatosInvalidosException(nombre + ": debe ser un número (por ejemplo 8,5).");
        }
    }

    /** Lee una marca en formato mm:ss o directamente en segundos. */
    public static int leerMarca(JTextField campo, String nombre) throws DatosInvalidosException {
        String t = campo.getText().trim();
        try {
            if (t.contains(":")) {
                String[] p = t.split(":");
                if (p.length != 2) throw new NumberFormatException();
                int min = Integer.parseInt(p[0].trim());
                int seg = Integer.parseInt(p[1].trim());
                if (min < 0 || seg < 0 || seg > 59) throw new NumberFormatException();
                return min * 60 + seg;
            }
            return Integer.parseInt(t);
        } catch (NumberFormatException e) {
            throw new DatosInvalidosException(nombre + ": usa el formato mm:ss (p. ej. 19:45) o segundos (1185).");
        }
    }

    public static void error(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component padre, String mensaje) {
        return JOptionPane.showConfirmDialog(padre, mensaje, "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Pregunta antes de sobrescribir un archivo existente. */
    public static boolean puedeEscribir(Component padre, File archivo) {
        return !archivo.exists() || confirmar(padre, "El archivo " + archivo.getName() + " ya existe. ¿Sobrescribirlo?");
    }

    /** Ofrece abrir el archivo generado con el programa predeterminado del sistema. */
    public static void ofrecerAbrir(Component padre, File archivo, String mensaje) {
        boolean puedeAbrir = Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN);
        if (puedeAbrir && confirmar(padre, mensaje + "\n\n¿Quieres abrirlo ahora?")) {
            try {
                Desktop.getDesktop().open(archivo);
            } catch (Exception e) {
                error(padre, "No se pudo abrir el archivo: " + e.getMessage());
            }
        } else if (!puedeAbrir) {
            info(padre, mensaje);
        }
    }

    public static File carpetaInicial() {
        File docs = new File(System.getProperty("user.home"), "Documents");
        return docs.isDirectory() ? docs : new File(System.getProperty("user.home"));
    }

    public static JFileChooser selectorGuardar(String titulo, String nombrePorDefecto) {
        JFileChooser fc = new JFileChooser(carpetaInicial());
        fc.setDialogTitle(titulo);
        fc.setSelectedFile(new File(carpetaInicial(), nombrePorDefecto));
        return fc;
    }

    public static DefaultTableModel modeloNoEditable(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    /** Formulario de dos columnas (etiqueta - campo). */
    public static JPanel formulario(String[] etiquetas, JComponent[] campos) {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < etiquetas.length; i++) {
            g.gridx = 0;
            g.gridy = i;
            g.weightx = 0;
            g.fill = GridBagConstraints.NONE;
            p.add(new JLabel(etiquetas[i]), g);
            g.gridx = 1;
            g.weightx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            p.add(campos[i], g);
        }
        return p;
    }
}
