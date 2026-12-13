package aula;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UtilidadesTextoTest {

    // contarVocales
    @Test
    void contarVocalesNormal() {
        assertEquals(5, UtilidadesTexto.contarVocales("murcielago"));
    }

    @Test
    void contarVocalesMayusculas() {
        assertEquals(3, UtilidadesTexto.contarVocales("CASA A"));
    }

    @Test
    void contarVocalesVacia() {
        assertEquals(0, UtilidadesTexto.contarVocales(""));
    }

    @Test
    void contarVocalesNull() {
        assertThrows(IllegalArgumentException.class, () -> UtilidadesTexto.contarVocales(null));
    }

    // invertir
    @Test
    void invertirNormal() {
        assertEquals("aloh", UtilidadesTexto.invertir("hola"));
    }

    @Test
    void invertirConEspacios() {
        assertEquals("b a", UtilidadesTexto.invertir("a b"));
    }

    @Test
    void invertirVacia() {
        assertEquals("", UtilidadesTexto.invertir(""));
    }

    @Test
    void invertirNull() {
        assertThrows(IllegalArgumentException.class, () -> UtilidadesTexto.invertir(null));
    }

    // esPalindromo
    @Test
    void palindromoSimple() {
        assertTrue(UtilidadesTexto.esPalindromo("oso"));
    }

    @Test
    void palindromoConEspaciosYMayusculas() {
        assertTrue(UtilidadesTexto.esPalindromo("Anita lava la tina"));
    }

    @Test
    void noEsPalindromo() {
        assertFalse(UtilidadesTexto.esPalindromo("hola"));
    }

    @Test
    void palindromoVacia() {
        assertTrue(UtilidadesTexto.esPalindromo(""));
    }

    @Test
    void palindromoNull() {
        assertThrows(IllegalArgumentException.class, () -> UtilidadesTexto.esPalindromo(null));
    }

    // contarPalabras
    @Test
    void contarPalabrasNormal() {
        assertEquals(2, UtilidadesTexto.contarPalabras("hola mundo"));
    }

    @Test
    void contarPalabrasVariosEspacios() {
        assertEquals(3, UtilidadesTexto.contarPalabras("  uno   dos  tres "));
    }

    @Test
    void contarPalabrasVacia() {
        assertEquals(0, UtilidadesTexto.contarPalabras(""));
        assertEquals(0, UtilidadesTexto.contarPalabras("    "));
    }

    @Test
    void contarPalabrasNull() {
        assertThrows(IllegalArgumentException.class, () -> UtilidadesTexto.contarPalabras(null));
    }
}
