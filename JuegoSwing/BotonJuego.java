import javax.swing.*;
import java.awt.*;

// Componente personalizado: botón redondeado que se dibuja a sí mismo
public class BotonJuego extends JButton {
    private static final Color COLOR_NORMAL = new Color(52, 73, 120);
    private static final Color COLOR_ENCIMA = new Color(70, 98, 160);
    private static final Color COLOR_PULSADO = new Color(30, 45, 80);
    private static final Color COLOR_DESACTIVADO = new Color(70, 70, 80);

    public BotonJuego(String texto) {
        super(texto);
        setFont(new Font("Arial", Font.BOLD, 16));
        setForeground(Color.WHITE);
        setPreferredSize(new Dimension(120, 44));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        // Sin foco para que las Key Bindings del panel sigan funcionando
        setFocusable(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getColorFondo());
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
        g2.setColor(new Color(255, 255, 255, 60));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
        g2.dispose();
        dibujarContenido(g);
    }

    // Por defecto dibuja el texto; las subclases pueden dibujar otra cosa
    protected void dibujarContenido(Graphics g) {
        super.paintComponent(g);
    }

    protected Color getColorFondo() {
        ButtonModel modelo = getModel();
        if (!isEnabled()) return COLOR_DESACTIVADO;
        if (modelo.isArmed() && modelo.isPressed()) return COLOR_PULSADO;
        if (modelo.isRollover()) return COLOR_ENCIMA;
        return COLOR_NORMAL;
    }
}
