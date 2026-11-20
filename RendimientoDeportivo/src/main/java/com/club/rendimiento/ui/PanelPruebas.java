package com.club.rendimiento.ui;

import com.club.rendimiento.modelo.Club;
import com.club.rendimiento.modelo.DatosInvalidosException;
import com.club.rendimiento.modelo.Deportista;
import com.club.rendimiento.modelo.PruebaRendimiento;
import com.club.rendimiento.util.Formato;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Registro de tests de 5 km. La marca se introduce como mm:ss y se guarda en segundos.
 */
public class PanelPruebas extends JPanel implements Refrescable {

    private final Club club;
    private final Runnable alCambiar;
    private final DefaultTableModel modelo = UtilUI.modeloNoEditable(
            "ID", "Fecha", "Deportista", "Marca", "Marca (s)");
    private final JTable tabla = new JTable(modelo);
    private final List<PruebaRendimiento> filas = new ArrayList<>();

    private final JComboBox<Deportista> cmbDeportista = new JComboBox<>();
    private final JTextField txtFecha = new JTextField(9);
    private final JTextField txtMarca = new JTextField(6);

    public PanelPruebas(Club club, Runnable alCambiar) {
        super(new BorderLayout(8, 8));
        this.club = club;
        this.alCambiar = alCambiar;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cargarSeleccion();
        });
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel form = UtilUI.formulario(
                new String[]{"Deportista:", "Fecha (dd/mm/aaaa):", "Marca 5 km (mm:ss):"},
                new JComponent[]{cmbDeportista, txtFecha, txtMarca});
        form.setBorder(BorderFactory.createTitledBorder("Test de 5 km"));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(boton("Limpiar", this::limpiar));
        botones.add(boton("Registrar", this::alta));
        botones.add(boton("Modificar", this::modificar));
        botones.add(boton("Eliminar", this::eliminar));

        JPanel sur = new JPanel(new BorderLayout());
        sur.add(form, BorderLayout.CENTER);
        sur.add(botones, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);

        txtFecha.setText(UtilUI.textoFecha(LocalDate.now()));
        refrescar();
    }

    private JButton boton(String texto, Runnable accion) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> accion.run());
        return b;
    }

    @Override
    public void refrescar() {
        Deportista dep = (Deportista) cmbDeportista.getSelectedItem();
        cmbDeportista.removeAllItems();
        for (Deportista d : club.getDeportistas()) cmbDeportista.addItem(d);
        if (dep != null) club.buscarDeportista(dep.getId()).ifPresent(cmbDeportista::setSelectedItem);

        modelo.setRowCount(0);
        filas.clear();
        for (PruebaRendimiento p : club.getPruebas()) {
            filas.add(p);
            modelo.addRow(new Object[]{p.getId(), Formato.fecha(p.getFecha()),
                    club.buscarDeportista(p.getIdDeportista()).map(Deportista::getNombre).orElse("?"),
                    Formato.marca(p.getMarcaSeg()), p.getMarcaSeg()});
        }
    }

    private PruebaRendimiento seleccionada() {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? null : filas.get(tabla.convertRowIndexToModel(fila));
    }

    private void cargarSeleccion() {
        PruebaRendimiento p = seleccionada();
        if (p == null) return;
        club.buscarDeportista(p.getIdDeportista()).ifPresent(cmbDeportista::setSelectedItem);
        txtFecha.setText(UtilUI.textoFecha(p.getFecha()));
        txtMarca.setText(Formato.marca(p.getMarcaSeg()));
    }

    private void limpiar() {
        tabla.clearSelection();
        txtFecha.setText(UtilUI.textoFecha(LocalDate.now()));
        txtMarca.setText("");
    }

    private PruebaRendimiento leerFormulario() throws DatosInvalidosException {
        Deportista d = (Deportista) cmbDeportista.getSelectedItem();
        if (d == null) throw new DatosInvalidosException("Selecciona un deportista (da de alta alguno primero).");
        return new PruebaRendimiento(d.getId(), UtilUI.leerFecha(txtFecha, "Fecha"), UtilUI.leerMarca(txtMarca, "Marca"));
    }

    private void alta() {
        try {
            club.altaPrueba(leerFormulario());
            alCambiar.run();
            limpiar();
        } catch (DatosInvalidosException ex) {
            UtilUI.error(this, ex.getMessage());
        }
    }

    private void modificar() {
        PruebaRendimiento actual = seleccionada();
        if (actual == null) {
            UtilUI.error(this, "Selecciona en la tabla la prueba que quieres modificar.");
            return;
        }
        try {
            club.modificarPrueba(actual.getId(), leerFormulario());
            alCambiar.run();
        } catch (DatosInvalidosException ex) {
            UtilUI.error(this, ex.getMessage());
        }
    }

    private void eliminar() {
        PruebaRendimiento actual = seleccionada();
        if (actual == null) {
            UtilUI.error(this, "Selecciona en la tabla la prueba que quieres eliminar.");
            return;
        }
        if (!UtilUI.confirmar(this, "¿Eliminar el test del " + Formato.fecha(actual.getFecha()) + "?")) return;
        try {
            club.eliminarPrueba(actual.getId());
            alCambiar.run();
        } catch (DatosInvalidosException ex) {
            UtilUI.error(this, ex.getMessage());
        }
    }
}
