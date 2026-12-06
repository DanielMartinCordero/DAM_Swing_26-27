import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

// COMPONENTE BASE

/**
 * Componente gráfico base de todos los personajes del juego.
 * <p>
 * Es un {@link JLabel} que muestra una imagen escalada al tamaño
 * indicado o, si la imagen no se encuentra, un texto alternativo
 * (normalmente un emoji). Proporciona el movimiento básico y la
 * detección de colisiones que heredan {@link Jugador} y {@link Enemigo}.
 *
 * @author Daniel Martín Cordero
 * @version 1.0
 * @see Jugador
 * @see Enemigo
 */
class Personaje extends JLabel {

    /**
     * Velocidad base del personaje, en píxeles por paso.
     * Las subclases la usan para calcular cuánto se desplazan.
     */
    protected int velocidad = 5;

    /**
     * Crea un personaje con su imagen, posición y tamaño.
     * <p>
     * Si la imagen de {@code ruta} existe, se escala a {@code ancho} x
     * {@code alto} y se usa como icono. Si no existe, se muestra el texto
     * {@code alternativa} centrado y con fuente Arial de tamaño 35.
     *
     * @param ruta        ruta del archivo de imagen del personaje
     * @param alternativa texto que se muestra si no se puede cargar la imagen
     * @param x           posición horizontal inicial, en píxeles
     * @param y           posición vertical inicial, en píxeles
     * @param ancho       ancho del personaje, en píxeles
     * @param alto        alto del personaje, en píxeles
     */
    public Personaje(String ruta, String alternativa,
                     int x, int y, int ancho, int alto) {

        super();

        ImageIcon icono = new ImageIcon(ruta);

        if (icono.getIconWidth() > 0) {
            Image imagen = icono.getImage()
                    .getScaledInstance(
                            ancho, alto, Image.SCALE_SMOOTH);

            setIcon(new ImageIcon(imagen));
        } else {
            setText(alternativa);
            setFont(new Font("Arial", Font.PLAIN, 35));
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        setBounds(x, y, ancho, alto);
    }

    /**
     * Desplaza el personaje desde su posición actual.
     *
     * @param dx desplazamiento horizontal, en píxeles
     *           (positivo hacia la derecha, negativo hacia la izquierda)
     * @param dy desplazamiento vertical, en píxeles
     *           (positivo hacia abajo, negativo hacia arriba)
     */
    public void mover(int dx, int dy) {
        setLocation(getX() + dx, getY() + dy);
    }

    /**
     * Comprueba si este personaje choca con otro.
     * <p>
     * Hay colisión cuando los rectángulos que ocupan ambos
     * personajes se solapan.
     *
     * @param otro personaje con el que se comprueba la colisión
     * @return {@code true} si los dos personajes se solapan;
     *         {@code false} en caso contrario
     */
    public boolean colisionaCon(Personaje otro) {
        return getBounds().intersects(otro.getBounds());
    }
}

// JUGADOR: HEREDA DE PERSONAJE

/**
 * Nave que controla el jugador.
 * <p>
 * Hereda de {@link Personaje} y se mueve en las cuatro direcciones
 * con los botones de la ventana, sin poder salir del escenario.
 * Cada pulsación la desplaza {@code velocidad * 4} píxeles.
 * Usa la imagen {@code imagenes/jugador.png} o, si no existe, el
 * emoji 🚀.
 *
 * @author Daniel Martín Cordero
 * @version 1.0
 * @see Personaje
 */
class Jugador extends Personaje {

    /**
     * Crea la nave del jugador, de 50 x 50 píxeles, en la posición indicada.
     *
     * @param x posición horizontal inicial, en píxeles
     * @param y posición vertical inicial, en píxeles
     */
    public Jugador(int x, int y) {
        super("imagenes/jugador.png", "🚀",
              x, y, 50, 50);
    }

    /**
     * Mueve la nave hacia la izquierda si no ha llegado al borde
     * izquierdo del escenario.
     */
    public void moverIzquierda() {
        if (getX() > 0) {
            mover(-velocidad * 4, 0);
        }
    }

    /**
     * Mueve la nave hacia la derecha si no ha llegado al borde
     * derecho del escenario.
     *
     * @param anchoPanel ancho del escenario, en píxeles
     */
    public void moverDerecha(int anchoPanel) {
        if (getX() + getWidth() < anchoPanel) {
            mover(velocidad * 4, 0);
        }
    }

    /**
     * Mueve la nave hacia arriba si no ha llegado al borde
     * superior del escenario.
     */
    public void moverArriba() {
        if (getY() > 0) {
            mover(0, -velocidad * 4);
        }
    }

    /**
     * Mueve la nave hacia abajo si no ha llegado al borde
     * inferior del escenario.
     *
     * @param altoPanel alto del escenario, en píxeles
     */
    public void moverAbajo(int altoPanel) {
        if (getY() + getHeight() < altoPanel) {
            mover(0, velocidad * 4);
        }
    }
}

// ENEMIGO: TAMBIÉN HEREDA DE PERSONAJE

/**
 * Invasor que se mueve solo por el escenario.
 * <p>
 * Hereda de {@link Personaje}. Avanza en diagonal y rebota al tocar
 * los bordes del escenario. Cuando choca con el jugador reaparece en
 * una posición aleatoria. Usa la imagen {@code imagenes/enemigo.png}
 * o, si no existe, el emoji 👾.
 *
 * @author Daniel Martín Cordero
 * @version 1.0
 * @see Personaje
 */
class Enemigo extends Personaje {

    /**
     * Desplazamiento horizontal en cada paso, en píxeles.
     * Cambia de signo al rebotar en un borde lateral.
     */
    private int dx;

    /**
     * Desplazamiento vertical en cada paso, en píxeles.
     * Cambia de signo al rebotar en el borde superior o inferior.
     */
    private int dy;

    /**
     * Crea un enemigo de 50 x 50 píxeles en la posición indicada.
     * Empieza moviéndose 3 píxeles a la derecha y 2 hacia abajo
     * en cada paso.
     *
     * @param x posición horizontal inicial, en píxeles
     * @param y posición vertical inicial, en píxeles
     */
    public Enemigo(int x, int y) {
        super("imagenes/enemigo.png", "👾",
              x, y, 50, 50);

        dx = 3;
        dy = 2;
    }

    /**
     * Avanza un paso y cambia de dirección si toca un borde.
     * <p>
     * Si llega a un borde lateral invierte {@link #dx}; si llega al
     * borde superior o inferior invierte {@link #dy}.
     *
     * @param ancho ancho del escenario, en píxeles
     * @param alto  alto del escenario, en píxeles
     */
    public void moverAutomaticamente(int ancho, int alto) {

        mover(dx, dy);

        if (getX() <= 0 || getX() + getWidth() >= ancho) {
            dx = -dx;
        }

        if (getY() <= 0 || getY() + getHeight() >= alto) {
            dy = -dy;
        }
    }

    /**
     * Coloca el enemigo en una posición aleatoria dentro del escenario.
     *
     * @param ancho ancho del escenario, en píxeles
     * @param alto  alto del escenario, en píxeles
     */
    public void reaparecer(int ancho, int alto) {

        Random aleatorio = new Random();

        int x = aleatorio.nextInt(
                Math.max(1, ancho - getWidth()));

        int y = aleatorio.nextInt(
                Math.max(1, alto - getHeight()));

        setLocation(x, y);
    }
}

// JUEGO PRINCIPAL

/**
 * Ventana principal del juego Invasores.
 * <p>
 * Contiene el escenario con la nave del jugador y dos enemigos, una
 * etiqueta con las vidas y los puntos, y los botones para mover la
 * nave. Un temporizador mueve los enemigos y comprueba las colisiones
 * cada 20 milisegundos. Cada choque con un enemigo quita una vida y,
 * al quedarse sin vidas, el juego termina.
 *
 * @author Daniel Martín Cordero
 * @version 1.0
 * @see Jugador
 * @see Enemigo
 */
public class JuegoInvasores extends JFrame {

    /** Panel con posicionamiento absoluto donde se mueven los personajes. */
    private JPanel escenario;

    /** Nave que controla el jugador. */
    private Jugador jugador;

    /** Primer enemigo del escenario. */
    private Enemigo enemigo1;

    /** Segundo enemigo del escenario. */
    private Enemigo enemigo2;

    /** Etiqueta de la parte superior que muestra las vidas y los puntos. */
    private JLabel etiquetaVidas;

    /** Vidas que le quedan al jugador. Empieza con 3. */
    private int vidas = 3;

    /** Puntos conseguidos por el jugador. */
    private int puntos = 0;

    /** Ancho del escenario, en píxeles. */
    private final int ANCHO = 600;

    /** Alto del escenario, en píxeles. */
    private final int ALTO = 400;

    /**
     * Temporizador que llama a {@link #actualizarJuego()} cada 20 ms
     * para mover los enemigos y comprobar colisiones.
     */
    private Timer temporizador;

    /**
     * Crea la ventana del juego y lo pone en marcha.
     * <p>
     * Monta el escenario con el jugador y los dos enemigos, la etiqueta
     * de vidas y puntos y los botones de movimiento; después arranca el
     * temporizador y muestra la ventana.
     */
    public JuegoInvasores() {

        setTitle("Invasores");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ESCENARIO
        escenario = new JPanel(null);
        escenario.setPreferredSize(
                new Dimension(ANCHO, ALTO));
        escenario.setBackground(Color.BLACK);

        jugador = new Jugador(275, 320);
        enemigo1 = new Enemigo(100, 80);
        enemigo2 = new Enemigo(430, 150);

        escenario.add(jugador);
        escenario.add(enemigo1);
        escenario.add(enemigo2);

        add(escenario, BorderLayout.CENTER);

        // INFORMACIÓN
        etiquetaVidas = new JLabel(
                "Vidas: 3    Puntos: 0");

        etiquetaVidas.setForeground(Color.WHITE);
        etiquetaVidas.setBackground(Color.DARK_GRAY);
        etiquetaVidas.setOpaque(true);
        etiquetaVidas.setFont(
                new Font("Arial", Font.BOLD, 18));
        etiquetaVidas.setHorizontalAlignment(
                SwingConstants.CENTER);

        add(etiquetaVidas, BorderLayout.NORTH);

        // BOTONES DE MOVIMIENTO
        JPanel controles = new JPanel(
                new FlowLayout());

        JButton izquierda = new JButton("←");
        JButton derecha = new JButton("→");
        JButton arriba = new JButton("↑");
        JButton abajo = new JButton("↓");

        izquierda.addActionListener(e ->
                jugador.moverIzquierda());

        derecha.addActionListener(e ->
                jugador.moverDerecha(escenario.getWidth()));

        arriba.addActionListener(e ->
                jugador.moverArriba());

        abajo.addActionListener(e ->
                jugador.moverAbajo(escenario.getHeight()));

        controles.add(izquierda);
        controles.add(derecha);
        controles.add(arriba);
        controles.add(abajo);

        add(controles, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setResizable(false);

        // MOVIMIENTO AUTOMÁTICO Y COLISIONES
        temporizador = new Timer(20, e -> actualizarJuego());
        temporizador.start();

        setVisible(true);
    }

    /**
     * Ejecuta un paso del juego: mueve los dos enemigos y comprueba
     * si alguno ha chocado con el jugador.
     * El temporizador lo llama cada 20 ms.
     */
    private void actualizarJuego() {

        enemigo1.moverAutomaticamente(
                escenario.getWidth(),
                escenario.getHeight());

        enemigo2.moverAutomaticamente(
                escenario.getWidth(),
                escenario.getHeight());

        comprobarColisiones();
    }

    /**
     * Comprueba si el jugador choca con cada uno de los enemigos y,
     * si es así, procesa la colisión.
     *
     * @see #procesarColision(Enemigo)
     */
    private void comprobarColisiones() {

        if (jugador.colisionaCon(enemigo1)) {
            procesarColision(enemigo1);
        }

        if (jugador.colisionaCon(enemigo2)) {
            procesarColision(enemigo2);
        }
    }

    /**
     * Aplica las consecuencias de chocar con un enemigo.
     * <p>
     * Resta una vida, hace reaparecer al enemigo en una posición
     * aleatoria y actualiza la etiqueta de vidas y puntos. Si no quedan
     * vidas, detiene el temporizador, muestra un mensaje de fin del
     * juego con los puntos y cierra la aplicación.
     *
     * @param enemigo enemigo que ha chocado con el jugador
     */
    private void procesarColision(Enemigo enemigo) {

        vidas--;
        enemigo.reaparecer(
                escenario.getWidth(),
                escenario.getHeight());

        etiquetaVidas.setText(
                "Vidas: " + vidas +
                "    Puntos: " + puntos);

        if (vidas <= 0) {

            temporizador.stop();

            JOptionPane.showMessageDialog(
                    this,
                    "Fin del juego. Puntos: " + puntos);

            System.exit(0);
        }
    }

    /**
     * Punto de entrada del programa.
     * Crea la ventana del juego en el hilo de eventos de Swing.
     *
     * @param args argumentos de la línea de comandos (no se usan)
     */
    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new JuegoInvasores());
    }
}
