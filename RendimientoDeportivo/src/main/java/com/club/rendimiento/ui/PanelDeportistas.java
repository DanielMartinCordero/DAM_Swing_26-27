package com.club.rendimiento.ui;

import com.club.rendimiento.util.Rutas;
import com.club.rendimiento.modelo.Club;
import com.club.rendimiento.modelo.DatosInvalidosException;
import com.club.rendimiento.modelo.Deportista;
import com.club.rendimiento.util.Formato;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * Alta, modificación y eliminación de deportistas.
 */
public class PanelDeportistas extends JPanel implements Refrescable {

    private static final String[] CATEGORIAS = {"Sub-16", "Sub-18", "Sub-20", "Sub-23", "Sénior", "Máster"};

    private final Club club;
    private final Runnable alCambiar;
    private final DefaultTableModel modelo = UtilUI.modeloNoEditable(
            "ID", "Nombre", "Edad", "Categoría", "Objetivo", "Marca inicial 5 km", "Fotografía");
    private final JTable tabla = new JTable(modelo);
    private final List<Deportista> filas = new ArrayList<>();

    private final JTextField txtId = new JTextField(8);
    private final JTextField txtNombre = new JTextField(20);
    private final JTextField txtEdad = new JTextField(4);
    private final JComboBox<String> cmbCategoria = new JComboBox<>(CATEGORIAS);
    private final JTextField txtObjetivo = new JTextField(20);
    private final JTextField txtMarca = new JTextField(6);
    private final JTextField txtFoto = new JTextField(20);

    public PanelDeportistas(Club club, Runnable alCambiar) {
        super(new BorderLayout(8, 8));
        this.club = club;
        this.alCambiar = alCambiar;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cargarSeleccion();
        });
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        cmbCategoria.setEditable(true);
        JButton btnFoto = new JButton("Examinar...");
        btnFoto.addActionListener(e -> elegirFoto());
        JPanel foto = new JPanel(new BorderLayout(4, 0));
        foto.add(txtFoto, BorderLayout.CENTER);
        foto.add(btnFoto, BorderLayout.EAST);

        JPanel form = UtilUI.formulario(
                new String[]{"ID:", "Nombre:", "Edad:", "Categoría:", "Objetivo de competición:",
                        "Marca inicial 5 km (mm:ss):", "Fotografía (opcional):"},
                new JComponent[]{txtId, txtNombre, txtEdad, cmbCategoria, txtObjetivo, txtMarca, foto});
        form.setBorder(BorderFactory.createTitledBorder("Datos del deportista"));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(boton("Nuevo", this::limpiar));
        botones.add(boton("Dar de alta", this::alta));
        botones.add(boton("Modificar", this::modificar));
        botones.add(boton("Eliminar", this::eliminar));

        JPanel sur = new JPanel(new BorderLayout());
        sur.add(form, BorderLayout.CENTER);
        sur.add(botones, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);
        refrescar();
    }

    private JButton boton(String texto, Runnable accion) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> accion.run());
        return b;
    }

    @Override
    public void refrescar() {
        modelo.setRowCount(0);
        filas.clear();
        for (Deportista d : club.getDeportistas()) {
            filas.add(d);
            modelo.addRow(new Object[]{d.getId(), d.getNombre(), d.getEdad(), d.getCategoria(), d.getObjetivo(),
                    Formato.marca(d.getMarcaInicial5k()), d.getRutaFoto() == null ? "-" : d.getRutaFoto()});
        }
    }

    private Deportista seleccionado() {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? null : filas.get(tabla.convertRowIndexToModel(fila));
    }

    private void cargarSeleccion() {
        Deportista d = seleccionado();
        if (d == null) return;
        txtId.setText(d.getId());
        txtId.setEditable(false);   // el ID es la clave: no se modifica
        txtNombre.setText(d.getNombre());
        txtEdad.setText(String.valueOf(d.getEdad()));
        cmbCategoria.setSelectedItem(d.getCategoria());
        txtObjetivo.setText(d.getObjetivo());
        txtMarca.setText(Formato.marca(d.getMarcaInicial5k()));
        txtFoto.setText(d.getRutaFoto() == null ? "" : d.getRutaFoto());
    }

    private void limpiar() {
        tabla.clearSelection();
        txtId.setEditable(true);
        for (JTextField t : new JTextField[]{txtId, txtNombre, txtEdad, txtObjetivo, txtMarca, txtFoto}) t.setText("");
        cmbCategoria.setSelectedIndex(0);
        txtId.requestFocus();
    }

    private Deportista leerFormulario() throws DatosInvalidosException {
        Object categoria = cmbCategoria.getSelectedItem();
        return new Deportista(txtId.getText(), txtNombre.getText(),
                UtilUI.leerEntero(txtEdad, "Edad"),
                categoria == null ? "" : categoria.toString(),
                txtObjetivo.getText(),
                UtilUI.leerMarca(txtMarca, "Marca inicial"),
                txtFoto.getText());
    }

    private void alta() {
        try {
            Deportista d = leerFormulario();
            club.altaDeportista(d);
            alCambiar.run();
            limpiar();
        } catch (DatosInvalidosException ex) {
            UtilUI.error(this, ex.getMessage());
        }
    }

    private void modificar() {
        Deportista actual = seleccionado();
        if (actual == null) {
            UtilUI.error(this, "Selecciona en la tabla el deportista que quieres modificar.");
            return;
        }
        try {
            Deportista d = leerFormulario();
            club.modificarDeportista(d);
            alCambiar.run();
        } catch (DatosInvalidosException ex) {
            UtilUI.error(this, ex.getMessage());
        }
    }

    private void eliminar() {
        Deportista d = seleccionado();
        if (d == null) {
            UtilUI.error(this, "Selecciona en la tabla el deportista que quieres eliminar.");
            return;
        }
        int sesiones = club.entrenamientosDe(d.getId(), null, null).size();
        int pruebas = club.pruebasDe(d.getId(), null, null).size();
        if (!UtilUI.confirmar(this, "Se eliminará a " + d.getNombre() + " junto con sus " + sesiones
                + " sesiones y " + pruebas + " pruebas. ¿Continuar?")) {
            return;
        }
        try {
            club.eliminarDeportista(d.getId());
            alCambiar.run();
            limpiar();
        } catch (DatosInvalidosException ex) {
            UtilUI.error(this, ex.getMessage());
        }
    }

    private void elegirFoto() {
        JFileChooser fc = new JFileChooser(Rutas.archivo("imagenes"));
        fc.setFileFilter(new FileNameExtensionFilter("Imágenes (png, jpg)", "png", "jpg", "jpeg"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            txtFoto.setText(fc.getSelectedFile().getPath());
        }
    }
}
