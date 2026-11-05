import javax.swing.SwingUtilities;

public class JuegoApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaJuego().setVisible(true));
    }
}
