package com.club.rendimiento.ui;

import com.club.rendimiento.modelo.Club;
import com.club.rendimiento.modelo.DatosInvalidosException;
import com.club.rendimiento.modelo.Deportista;
import com.club.rendimiento.modelo.Entrenamiento;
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
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/**
 * Registro, modificación y eliminación de sesiones de entrenamiento.
 */
public class PanelEntrenamientos extends JPanel implements Refrescable {

    private static final String TODOS = "Todos los deportistas";

    private final Club club;
    private final Runnable alCambiar;
    private final DefaultTableModel modelo = UtilUI.modeloNoEditable(
            "ID", "Fecha", "Deportista", "Tipo", "Duración (min)", "Distancia (km)", "FC media", "RPE", "Carga (UA)");
    private final JTable tabla = new JTable(modelo);
    private final List<Entrenamiento> filas = new ArrayList<>();
    private final JComboBox<Object> cmbFiltro = new JComboBox<>();

    private final JComboBox<Deportista> cmbDeportista = new JComboBox<>();
    private final JTextField txtFecha = new JTextField(9);
    private final JComboBox<String> cmbTipo = new JComboBox<>(Entrenamiento.TIPOS);
    private final JTextField txtDuracion = new JTextField(5);
    private final JTextField txtDistancia = new JTextField(5);
    private final JTextField txtFc = new JTextField(5);
    private final JSpinner spnRpe = new JSpinner(new SpinnerNumberModel(5, 1, 10, 1));

    public PanelEntrenamientos(Club club, Runnable alCambiar) {
        super(new BorderLayout(8, 8));
        this.club = club;
        this.alCambiar = alCambiar;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.add(new JLabel("Mostrar:"));
        norte.add(cmbFiltro);
        cmbFiltro.addActionListener(e -> cargarTabla());
        add(norte, BorderLayout.NORTH);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cargarSeleccion();
        });
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel form = UtilUI.formulario(
                new String[]{"Deportista:", "Fecha (dd/mm/aaaa):", "Tipo de sesión:", "Duración (min):",
                        "Distancia (km):", "FC media (ppm):", "Esfuerzo percibido (RPE 1-10):"},
                new JComponent[]{cmbDeportista, txtFecha, cmbTipo, txtDuracion, txtDistancia, txtFc, spnRpe});
        form.setBorder(BorderFactory.createTitledBorder("Sesión de entrenamiento"));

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
        Object filtro = cmbFiltro.getSelectedItem();
        Deportista dep = (Deportista) cmbDeportista.getSelectedItem();
        cmbFiltro.removeAllItems();
        cmbFiltro.addItem(TODOS);
        cmbDeportista.removeAllItems();
        for (Deportista d : club.getDeportistas()) {
            cmbFiltro.addItem(d);
            cmbDeportista.addItem(d);
        }
        if (filtro instanceof Deportista f) club.buscarDeportista(f.getId()).ifPresent(cmbFiltro::setSelectedItem);
        if (dep != null) club.buscarDeportista(dep.getId()).ifPresent(cmbDeportista::setSelectedItem);
        cargarTabla();
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        filas.clear();
        Object filtro = cmbFiltro.getSelectedItem();
        List<Entrenamiento> lista = filtro instanceof Deportista d
                ? club.entrenamientosDe(d.getId(), null, null) : club.getEntrenamientos();
        for (Entrenamiento e : lista) {
            filas.add(e);
            modelo.addRow(new Object[]{e.getId(), Formato.fecha(e.getFecha()),
                    club.buscarDeportista(e.getIdDeportista()).map(Deportista::getNombre).orElse("?"),
                    e.getTipo(), e.getDuracionMin(), Formato.num(e.getDistanciaKm(), 2), e.getFcMedia(), e.getRpe(),
                    Formato.num(e.getCarga(), 0)});
        }
    }

    private Entrenamiento seleccionado() {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? null : filas.get(tabla.convertRowIndexToModel(fila));
    }

    private void cargarSeleccion() {
        Entrenamiento e = seleccionado();
        if (e == null) return;
        club.buscarDeportista(e.getIdDeportista()).ifPresent(cmbDeportista::setSelectedItem);
        txtFecha.setText(UtilUI.textoFecha(e.getFecha()));
        cmbTipo.setSelectedItem(e.getTipo());
        txtDuracion.setText(String.valueOf(e.getDuracionMin()));
        txtDistancia.setText(Formato.num(e.getDistanciaKm(), 2));
        txtFc.setText(String.valueOf(e.getFcMedia()));
        spnRpe.setValue(e.getRpe());
    }

    private void limpiar() {
        tabla.clearSelection();
        txtFecha.setText(UtilUI.textoFecha(LocalDate.now()));
        txtDuracion.setText("");
        txtDistancia.setText("");
        txtFc.setText("");
        spnRpe.setValue(5);
    }

    private Entrenamiento leerFormulario() throws DatosInvalidosException {
        Deportista d = (Deportista) cmbDeportista.getSelectedItem();
        if (d == null) throw new DatosInvalidosException("Selecciona un deportista (da de alta alguno primero).");
        return new Entrenamiento(UtilUI.leerFecha(txtFecha, "Fecha"), d.getId(), (String) cmbTipo.getSelectedItem(),
                UtilUI.leerEntero(txtDuracion, "Duración"), UtilUI.leerDecimal(txtDistancia, "Distancia"),
                UtilUI.leerEntero(txtFc, "FC media"), (Integer) spnRpe.getValue());
    }

    private void alta() {
        try {
            club.altaEntrenamiento(leerFormulario());
            alCambiar.run();
        } catch (DatosInvalidosException ex) {
            UtilUI.error(this, ex.getMessage());
        }
    }

    private void modificar() {
        Entrenamiento actual = seleccionado();
        if (actual == null) {
            UtilUI.error(this, "Selecciona en la tabla la sesión que quieres modificar.");
            return;
        }
        try {
            club.modificarEntrenamiento(actual.getId(), leerFormulario());
            alCambiar.run();
        } catch (DatosInvalidosException ex) {
            UtilUI.error(this, ex.getMessage());
        }
    }

    private void eliminar() {
        Entrenamiento actual = seleccionado();
        if (actual == null) {
            UtilUI.error(this, "Selecciona en la tabla la sesión que quieres eliminar.");
            return;
        }
        if (!UtilUI.confirmar(this, "¿Eliminar la sesión " + actual.getId() + " del " + Formato.fecha(actual.getFecha()) + "?")) {
            return;
        }
        try {
            club.eliminarEntrenamiento(actual.getId());
            alCambiar.run();
        } catch (DatosInvalidosException ex) {
            UtilUI.error(this, ex.getMessage());
        }
    }
}
