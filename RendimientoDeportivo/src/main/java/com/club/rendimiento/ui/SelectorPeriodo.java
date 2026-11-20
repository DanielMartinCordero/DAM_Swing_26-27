package com.club.rendimiento.ui;

import com.club.rendimiento.modelo.Club;
import com.club.rendimiento.modelo.DatosInvalidosException;
import com.club.rendimiento.modelo.Deportista;
import com.club.rendimiento.modelo.Validador;
import java.awt.FlowLayout;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Selector reutilizable de deportista (opcional) y periodo (fecha inicial y final).
 */
public class SelectorPeriodo extends JPanel implements Refrescable {

    private final Club club;
    private final JComboBox<Deportista> cmbDeportista;
    private final JTextField txtDesde = new JTextField(9);
    private final JTextField txtHasta = new JTextField(9);

    public SelectorPeriodo(Club club, boolean conDeportista) {
        super(new FlowLayout(FlowLayout.LEFT, 8, 6));
        this.club = club;
        if (conDeportista) {
            cmbDeportista = new JComboBox<>();
            add(new JLabel("Deportista:"));
            add(cmbDeportista);
        } else {
            cmbDeportista = null;
        }
        add(new JLabel("Desde (dd/mm/aaaa):"));
        add(txtDesde);
        add(new JLabel("Hasta:"));
        add(txtHasta);
        JButton btnTodo = new JButton("Todo el registro");
        btnTodo.addActionListener(e -> periodoCompleto());
        add(btnTodo);
        refrescar();
        periodoCompleto();
    }

    /** Rellena las fechas con la primera y la última fecha que hay en los datos. */
    public void periodoCompleto() {
        LocalDate hoy = LocalDate.now();
        txtDesde.setText(UtilUI.textoFecha(club.primeraFecha().orElse(hoy.minusWeeks(8))));
        txtHasta.setText(UtilUI.textoFecha(club.ultimaFecha().orElse(hoy)));
    }

    @Override
    public void refrescar() {
        if (cmbDeportista == null) return;
        Deportista seleccionado = (Deportista) cmbDeportista.getSelectedItem();
        cmbDeportista.removeAllItems();
        for (Deportista d : club.getDeportistas()) cmbDeportista.addItem(d);
        if (seleccionado != null) {
            club.buscarDeportista(seleccionado.getId()).ifPresent(cmbDeportista::setSelectedItem);
        }
    }

    public Deportista getDeportista() throws DatosInvalidosException {
        Deportista d = cmbDeportista == null ? null : (Deportista) cmbDeportista.getSelectedItem();
        if (d == null) throw new DatosInvalidosException("Selecciona un deportista.");
        return d;
    }

    public LocalDate getDesde() throws DatosInvalidosException {
        return UtilUI.leerFecha(txtDesde, "Fecha inicial");
    }

    public LocalDate getHasta() throws DatosInvalidosException {
        LocalDate hasta = UtilUI.leerFecha(txtHasta, "Fecha final");
        Validador.validarPeriodo(getDesde(), hasta);
        return hasta;
    }
}
