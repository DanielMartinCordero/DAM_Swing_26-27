import java.awt.*;
import java.util.function.Consumer;

// Botón de dirección: dibuja un triángulo y avisa mientras se mantiene pulsado
public class BotonFlecha extends BotonJuego {
    private final boolean haciaIzquierda;
    private boolean pulsado = false;

    public BotonFlecha(boolean haciaIzquierda, Consumer<Boolean> alCambiarPulsado) {
        super("");
        this.haciaIzquierda = haciaIzquierda;
        setPreferredSize(new Dimension(90, 44));

        // El modelo del botón indica si el ratón lo mantiene pulsado
        getModel().addChangeListener(e -> {
            boolean ahora = getModel().isArmed() && getModel().isPressed();
            if (ahora != pulsado) {
                pulsado = ahora;
                alCambiarPulsado.accept(pulsado);
            }
        });
    }

    @Override
    protected void dibujarContenido(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isEnabled() ? Color.WHITE : Color.GRAY);
        int cx = getWidth() / 2;
        int cy = getHeight() / 2;
        int t = 10;
        Polygon triangulo = haciaIzquierda
                ? new Polygon(new int[]{cx - t, cx + t, cx + t}, new int[]{cy, cy - t, cy + t}, 3)
                : new Polygon(new int[]{cx + t, cx - t, cx - t}, new int[]{cy, cy - t, cy + t}, 3);
        g2.fillPolygon(triangulo);
        g2.dispose();
    }
}
