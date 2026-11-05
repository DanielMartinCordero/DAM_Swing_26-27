import java.awt.Rectangle;

// Pelota que rebota. Guarda la posición en double para que los ángulos sean suaves
public class Pelota extends ObjetoJuego {
    private static final double VELOCIDAD_INICIAL = 5.0;
    private static final double VELOCIDAD_MAXIMA = 10.0;
    private static final double ANGULO_MAXIMO = Math.toRadians(60);

    private double posX;
    private double posY;
    private double dx;
    private double dy;
    private double velocidad = VELOCIDAD_INICIAL;

    public Pelota(int x, int y) {
        super(x, y, 14, 14);
        posX = x;
        posY = y;
    }

    public void mover() {
        posX += dx;
        posY += dy;
        sincronizar();
    }

    // Lanza la pelota hacia arriba con un pequeño ángulo
    public void lanzar() {
        velocidad = VELOCIDAD_INICIAL;
        dx = velocidad * Math.sin(Math.toRadians(20));
        dy = -velocidad * Math.cos(Math.toRadians(20));
    }

    public void parar() {
        dx = 0;
        dy = 0;
    }

    // Coloca la pelota encima de la plataforma (antes de lanzarla)
    public void colocarSobre(Plataforma plataforma) {
        posX = plataforma.getCentroX() - ancho / 2.0;
        posY = plataforma.getY() - alto - 1;
        sincronizar();
    }

    // Rebota contra las paredes. Devuelve false si la pelota se ha caído por abajo
    public boolean rebotarEnBordes(int anchoPanel, int altoPanel) {
        if (posX <= 0) {
            posX = 0;
            dx = Math.abs(dx);
        } else if (posX + ancho >= anchoPanel) {
            posX = anchoPanel - ancho;
            dx = -Math.abs(dx);
        }
        if (posY <= 0) {
            posY = 0;
            dy = Math.abs(dy);
        }
        sincronizar();
        return posY < altoPanel;
    }

    // El ángulo de salida depende de en qué parte de la plataforma golpea
    public boolean rebotarEnPlataforma(Plataforma plataforma) {
        if (dy <= 0 || !colisionaCon(plataforma)) {
            return false;
        }
        double distancia = (getCentroX() - plataforma.getCentroX()) / (plataforma.getAncho() / 2.0);
        distancia = Math.max(-1, Math.min(1, distancia));
        double angulo = distancia * ANGULO_MAXIMO;
        dx = velocidad * Math.sin(angulo);
        dy = -velocidad * Math.cos(angulo);
        posY = plataforma.getY() - alto - 1;
        sincronizar();
        return true;
    }

    // Rebota contra un bloque invirtiendo el eje por el que ha entrado menos
    public void rebotarEnBloque(Bloque bloque) {
        Rectangle solape = getBounds().intersection(bloque.getBounds());
        if (solape.width < solape.height) {
            dx = -dx;
            posX += dx > 0 ? solape.width : -solape.width;
        } else {
            dy = -dy;
            posY += dy > 0 ? solape.height : -solape.height;
        }
        sincronizar();
    }

    public void acelerar() {
        double nuevaVelocidad = Math.min(VELOCIDAD_MAXIMA, velocidad + 0.15);
        dx = dx / velocidad * nuevaVelocidad;
        dy = dy / velocidad * nuevaVelocidad;
        velocidad = nuevaVelocidad;
    }

    private void sincronizar() {
        x = (int) Math.round(posX);
        y = (int) Math.round(posY);
    }
}
