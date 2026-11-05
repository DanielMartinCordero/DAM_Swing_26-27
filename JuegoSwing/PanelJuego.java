import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

// Escenario del juego: guarda el modelo, lo actualiza con un Timer y lo dibuja
public class PanelJuego extends JPanel {
    public static final int ANCHO = 640;
    public static final int ALTO = 480;

    private static final int FILAS = 6;
    private static final int COLUMNAS = 10;
    private static final int ANCHO_BLOQUE = 56;
    private static final int ALTO_BLOQUE = 20;
    private static final int SEPARACION = 4;
    private static final int VIDAS_INICIALES = 3;
    private static final Color[] COLORES_FILAS = {
            new Color(231, 76, 60), new Color(230, 126, 34), new Color(241, 196, 15),
            new Color(46, 204, 113), new Color(52, 152, 219), new Color(155, 89, 182)
    };

    private final Plataforma plataforma = new Plataforma(ANCHO / 2 - 50, ALTO - 40);
    private final Pelota pelota = new Pelota(0, 0);
    private final List<Bloque> bloques = new ArrayList<>();
    private final Timer timer;

    private EstadoJuego estado = EstadoJuego.INICIO;
    private boolean pelotaEnPlataforma = true;
    private int puntos = 0;
    private int vidas = VIDAS_INICIALES;
    private int record = 0;

    // Dirección pedida por teclado y por los botones de pantalla
    private boolean teclaIzquierda, teclaDerecha;
    private boolean botonIzquierda, botonDerecha;

    // Se avisa a la ventana para que actualice sus botones
    private Runnable alCambiarEstado = () -> { };

    public PanelJuego() {
        setPreferredSize(new Dimension(ANCHO, ALTO));
        setBackground(new Color(18, 22, 38));

        configurarTecla("pressed LEFT", "izqOn", () -> teclaIzquierda = true);
        configurarTecla("released LEFT", "izqOff", () -> teclaIzquierda = false);
        configurarTecla("pressed RIGHT", "derOn", () -> teclaDerecha = true);
        configurarTecla("released RIGHT", "derOff", () -> teclaDerecha = false);
        configurarTecla("pressed A", "aOn", () -> teclaIzquierda = true);
        configurarTecla("released A", "aOff", () -> teclaIzquierda = false);
        configurarTecla("pressed D", "dOn", () -> teclaDerecha = true);
        configurarTecla("released D", "dOff", () -> teclaDerecha = false);
        configurarTecla("pressed SPACE", "lanzar", this::lanzar);
        configurarTecla("pressed P", "pausa", this::alternarPausa);
        configurarTecla("pressed R", "reiniciar", this::reiniciar);

        crearBloques();
        pelota.colocarSobre(plataforma);

        // Un único Timer para toda la partida (~60 fotogramas por segundo)
        timer = new Timer(16, e -> actualizarJuego());
    }

    private void configurarTecla(String tecla, String nombre, Runnable accion) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla), nombre);
        getActionMap().put(nombre, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accion.run();
            }
        });
    }

    private void crearBloques() {
        bloques.clear();
        int anchoTotal = COLUMNAS * ANCHO_BLOQUE + (COLUMNAS - 1) * SEPARACION;
        int margenX = (ANCHO - anchoTotal) / 2;
        for (int fila = 0; fila < FILAS; fila++) {
            for (int col = 0; col < COLUMNAS; col++) {
                int x = margenX + col * (ANCHO_BLOQUE + SEPARACION);
                int y = 60 + fila * (ALTO_BLOQUE + SEPARACION);
                int resistencia = fila == 0 ? 2 : 1;
                bloques.add(new Bloque(x, y, ANCHO_BLOQUE, ALTO_BLOQUE, resistencia, COLORES_FILAS[fila]));
            }
        }
    }

    // ---------- Acciones que pueden llegar desde teclado o desde botones ----------

    public void setBotonIzquierda(boolean pulsado) { botonIzquierda = pulsado; }
    public void setBotonDerecha(boolean pulsado) { botonDerecha = pulsado; }

    // Empieza la partida o lanza la pelota que está sobre la plataforma
    public void lanzar() {
        if (estado == EstadoJuego.INICIO) {
            cambiarEstado(EstadoJuego.JUGANDO);
            timer.start();
        }
        if (estado == EstadoJuego.JUGANDO && pelotaEnPlataforma) {
            pelotaEnPlataforma = false;
            pelota.lanzar();
        }
    }

    public void alternarPausa() {
        if (estado == EstadoJuego.JUGANDO) {
            timer.stop();
            cambiarEstado(EstadoJuego.PAUSA);
        } else if (estado == EstadoJuego.PAUSA) {
            cambiarEstado(EstadoJuego.JUGANDO);
            timer.start();
        }
        repaint();
    }

    public void reiniciar() {
        timer.stop();
        puntos = 0;
        vidas = VIDAS_INICIALES;
        crearBloques();
        plataforma.setPosicion(ANCHO / 2 - plataforma.getAncho() / 2, ALTO - 40);
        prepararPelota();
        cambiarEstado(EstadoJuego.INICIO);
        repaint();
    }

    public EstadoJuego getEstado() { return estado; }

    public void setAlCambiarEstado(Runnable alCambiarEstado) {
        this.alCambiarEstado = alCambiarEstado;
    }

    // ---------- Lógica del juego ----------

    private void actualizarJuego() {
        if (estado != EstadoJuego.JUGANDO) return;

        moverPlataforma();

        if (pelotaEnPlataforma) {
            pelota.colocarSobre(plataforma);
        } else {
            pelota.mover();
            comprobarColisiones();
        }
        repaint();
    }

    private void moverPlataforma() {
        int direccion = 0;
        if (teclaIzquierda || botonIzquierda) direccion--;
        if (teclaDerecha || botonDerecha) direccion++;
        plataforma.mover(direccion, getWidth());
    }

    private void comprobarColisiones() {
        if (!pelota.rebotarEnBordes(getWidth(), getHeight())) {
            perderVida();
            return;
        }

        pelota.rebotarEnPlataforma(plataforma);

        // Solo se procesa un bloque por fotograma para que el rebote sea limpio
        for (Bloque bloque : bloques) {
            if (pelota.colisionaCon(bloque)) {
                pelota.rebotarEnBloque(bloque);
                if (bloque.golpear()) {
                    bloques.remove(bloque);
                    puntos += 10;
                    pelota.acelerar();
                } else {
                    puntos += 5;
                }
                break;
            }
        }

        if (bloques.isEmpty()) {
            terminarPartida(EstadoJuego.VICTORIA);
        }
    }

    private void perderVida() {
        vidas--;
        if (vidas <= 0) {
            terminarPartida(EstadoJuego.DERROTA);
        } else {
            prepararPelota();
        }
    }

    private void prepararPelota() {
        pelota.parar();
        pelota.colocarSobre(plataforma);
        pelotaEnPlataforma = true;
    }

    private void terminarPartida(EstadoJuego resultado) {
        timer.stop();
        record = Math.max(record, puntos);
        cambiarEstado(resultado);
    }

    private void cambiarEstado(EstadoJuego nuevo) {
        estado = nuevo;
        alCambiarEstado.run();
    }

    // ---------- Dibujo: solo pinta el estado, nunca lo modifica ----------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        dibujarMarcador(g2);
        dibujarBloques(g2);

        g2.setColor(new Color(236, 240, 241));
        g2.fillRoundRect(plataforma.getX(), plataforma.getY(), plataforma.getAncho(), plataforma.getAlto(), 10, 10);

        g2.setColor(Color.WHITE);
        g2.fillOval(pelota.getX(), pelota.getY(), pelota.getAncho(), pelota.getAlto());

        dibujarMensajeEstado(g2);
    }

    private void dibujarMarcador(Graphics2D g2) {
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        g2.setColor(new Color(189, 195, 199));
        g2.drawString("Puntos: " + puntos, 16, 28);
        g2.drawString("Récord: " + record, ANCHO / 2 - 45, 28);
        g2.drawString("Vidas:", ANCHO - 140, 28);
        g2.setColor(new Color(231, 76, 60));
        for (int i = 0; i < vidas; i++) {
            g2.fillOval(ANCHO - 82 + i * 22, 15, 14, 14);
        }
    }

    private void dibujarBloques(Graphics2D g2) {
        for (Bloque bloque : bloques) {
            Color color = bloque.getColor();
            // Los bloques resistentes se ven más oscuros hasta recibir el primer golpe
            g2.setColor(bloque.getResistencia() > 1 ? color.darker() : color);
            g2.fillRoundRect(bloque.getX(), bloque.getY(), bloque.getAncho(), bloque.getAlto(), 6, 6);
            if (bloque.getResistencia() > 1) {
                g2.setColor(color.brighter());
                g2.drawRoundRect(bloque.getX(), bloque.getY(), bloque.getAncho() - 1, bloque.getAlto() - 1, 6, 6);
            }
        }
    }

    private void dibujarMensajeEstado(Graphics2D g2) {
        switch (estado) {
            case INICIO -> dibujarMensaje(g2, "ROMPE BLOQUES", "Pulsa Jugar o ESPACIO para empezar");
            case PAUSA -> dibujarMensaje(g2, "PAUSA", "Pulsa Reanudar o P para continuar");
            case VICTORIA -> dibujarMensaje(g2, "¡HAS GANADO!", "Puntos: " + puntos + "  ·  Pulsa Reiniciar o R");
            case DERROTA -> dibujarMensaje(g2, "FIN DE LA PARTIDA", "Puntos: " + puntos + "  ·  Pulsa Reiniciar o R");
            case JUGANDO -> {
                if (pelotaEnPlataforma) {
                    g2.setFont(new Font("Arial", Font.PLAIN, 15));
                    g2.setColor(new Color(189, 195, 199));
                    centrarTexto(g2, "Pulsa Lanzar o ESPACIO", ALTO - 70);
                }
            }
        }
    }

    private void dibujarMensaje(Graphics2D g2, String titulo, String subtitulo) {
        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRect(0, ALTO / 2 - 60, ANCHO, 120);
        g2.setFont(new Font("Arial", Font.BOLD, 34));
        g2.setColor(Color.WHITE);
        centrarTexto(g2, titulo, ALTO / 2 - 5);
        g2.setFont(new Font("Arial", Font.PLAIN, 16));
        g2.setColor(new Color(189, 195, 199));
        centrarTexto(g2, subtitulo, ALTO / 2 + 30);
    }

    private void centrarTexto(Graphics2D g2, String texto, int y) {
        int ancho = g2.getFontMetrics().stringWidth(texto);
        g2.drawString(texto, (ANCHO - ancho) / 2, y);
    }
}
