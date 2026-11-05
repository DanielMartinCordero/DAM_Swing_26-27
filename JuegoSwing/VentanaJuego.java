import javax.swing.*;
import java.awt.*;

// Ventana principal: escenario en el centro y botones de control abajo
public class VentanaJuego extends JFrame {
    private final PanelJuego panelJuego = new PanelJuego();
    private final BotonJuego btnLanzar = new BotonJuego("Jugar");
    private final BotonJuego btnPausa = new BotonJuego("Pausa");
    private final BotonJuego btnReiniciar = new BotonJuego("Reiniciar");

    public VentanaJuego() {
        super("Rompe Bloques");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(panelJuego, BorderLayout.CENTER);
        add(crearPanelControles(), BorderLayout.SOUTH);

        panelJuego.setAlCambiarEstado(this::actualizarBotones);
        actualizarBotones();

        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JPanel crearPanelControles() {
        JPanel controles = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        controles.setBackground(new Color(28, 34, 56));

        // Las flechas mueven la plataforma mientras se mantienen pulsadas
        BotonFlecha btnIzquierda = new BotonFlecha(true, panelJuego::setBotonIzquierda);
        BotonFlecha btnDerecha = new BotonFlecha(false, panelJuego::setBotonDerecha);

        btnLanzar.addActionListener(e -> panelJuego.lanzar());
        btnPausa.addActionListener(e -> panelJuego.alternarPausa());
        btnReiniciar.addActionListener(e -> panelJuego.reiniciar());

        controles.add(btnIzquierda);
        controles.add(btnLanzar);
        controles.add(btnDerecha);
        controles.add(Box.createHorizontalStrut(20));
        controles.add(btnPausa);
        controles.add(btnReiniciar);
        return controles;
    }

    private void actualizarBotones() {
        EstadoJuego estado = panelJuego.getEstado();
        btnLanzar.setText(estado == EstadoJuego.INICIO ? "Jugar" : "Lanzar");
        btnLanzar.setEnabled(estado == EstadoJuego.INICIO || estado == EstadoJuego.JUGANDO);
        btnPausa.setText(estado == EstadoJuego.PAUSA ? "Reanudar" : "Pausa");
        btnPausa.setEnabled(estado == EstadoJuego.JUGANDO || estado == EstadoJuego.PAUSA);
    }
}
