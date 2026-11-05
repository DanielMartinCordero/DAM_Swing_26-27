import java.awt.Rectangle;

// Clase base del modelo: cualquier elemento del juego que ocupa un rectángulo
public abstract class ObjetoJuego {
    protected int x;
    protected int y;
    protected final int ancho;
    protected final int alto;

    public ObjetoJuego(int x, int y, int ancho, int alto) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, ancho, alto);
    }

    public boolean colisionaCon(ObjetoJuego otro) {
        return getBounds().intersects(otro.getBounds());
    }

    public void setPosicion(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getAncho() { return ancho; }
    public int getAlto() { return alto; }
    public int getCentroX() { return x + ancho / 2; }
}
