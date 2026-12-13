package aula;

// Si el texto es null se lanza IllegalArgumentException
public class UtilidadesTexto {

    public static int contarVocales(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("Texto null");
        }
        String vocales = "aeiouáéíóú";
        String minusculas = texto.toLowerCase();
        int contador = 0;
        for (int i = 0; i < minusculas.length(); i++) {
            if (vocales.indexOf(minusculas.charAt(i)) != -1) {
                contador++;
            }
        }
        return contador;
    }

    public static String invertir(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("Texto null");
        }
        String resultado = "";
        for (int i = texto.length() - 1; i >= 0; i--) {
            resultado = resultado + texto.charAt(i);
        }
        return resultado;
    }

    // Ignora mayusculas y espacios. La cadena vacia cuenta como palindromo
    public static boolean esPalindromo(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("Texto null");
        }
        String limpio = texto.replace(" ", "").toLowerCase();
        return limpio.equals(invertir(limpio));
    }

    // Si esta vacia o solo tiene espacios devuelve 0
    public static int contarPalabras(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("Texto null");
        }
        String limpio = texto.trim();
        if (limpio.isEmpty()) {
            return 0;
        }
        String[] palabras = limpio.split(" +");
        return palabras.length;
    }
}
