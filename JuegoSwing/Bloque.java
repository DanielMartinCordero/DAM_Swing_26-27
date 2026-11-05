import java.awt.Color;

// Bloque que hay que destruir. Los de la fila superior aguantan dos golpes
public class Bloque extends ObjetoJuego {
    private int resistencia;
    private final Color color;

    public Bloque(int x, int y, int ancho, int alto, int resistencia, Color color) {
        super(x, y, ancho, alto);
        this.resistencia = resistencia;
        this.color = color;
    }

    // Devuelve true si el golpe lo ha destruido
    public boolean golpear() {
        resistencia--;
        return resistencia <= 0;
    }

    public int getResistencia() { return resistencia; }
    public Color getColor() { return color; }
}
