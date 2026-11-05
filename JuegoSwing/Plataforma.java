// Plataforma controlada por el jugador. Solo se mueve en horizontal
public class Plataforma extends ObjetoJuego {
    private final int velocidad = 7;

    public Plataforma(int x, int y) {
        super(x, y, 100, 14);
    }

    // direccion: -1 izquierda, 1 derecha, 0 quieta
    public void mover(int direccion, int anchoPanel) {
        x += direccion * velocidad;
        x = Math.max(0, Math.min(x, anchoPanel - ancho));
    }
}
