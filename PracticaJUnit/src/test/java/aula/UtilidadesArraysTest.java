package aula;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UtilidadesArraysTest {

    @Test
    void maximoNormal() {
        assertEquals(9, UtilidadesArrays.maximo(new int[]{3, 9, 1}));
    }

    @Test
    void maximoNegativos() {
        assertEquals(-2, UtilidadesArrays.maximo(new int[]{-5, -2, -9}));
    }

    @Test
    void maximoRepetido() {
        assertEquals(7, UtilidadesArrays.maximo(new int[]{7, 2, 7}));
    }

    @Test
    void maximoVacio() {
        assertThrows(IllegalArgumentException.class, () -> UtilidadesArrays.maximo(new int[0]));
    }

    @Test
    void mediaNormal() {
        assertEquals(1.5, UtilidadesArrays.media(new int[]{1, 2}), 0.001);
    }

    @Test
    void mediaNegativos() {
        assertEquals(0.0, UtilidadesArrays.media(new int[]{-4, 4}), 0.001);
    }

    @Test
    void mediaVacio() {
        assertThrows(IllegalArgumentException.class, () -> UtilidadesArrays.media(new int[0]));
    }

    @Test
    void contarParesNormal() {
        assertEquals(2, UtilidadesArrays.contarPares(new int[]{1, 2, 3, 4}));
    }

    @Test
    void contarParesNegativosYCero() {
        assertEquals(3, UtilidadesArrays.contarPares(new int[]{-4, -3, 0, 7, -2}));
    }

    @Test
    void contarParesVacio() {
        assertEquals(0, UtilidadesArrays.contarPares(new int[0]));
    }

    @Test
    void invertirNormal() {
        assertArrayEquals(new int[]{3, 2, 1}, UtilidadesArrays.invertir(new int[]{1, 2, 3}));
    }

    @Test
    void invertirVacio() {
        assertArrayEquals(new int[0], UtilidadesArrays.invertir(new int[0]));
    }

    @Test
    void invertirNoCambiaOriginal() {
        int[] original = {1, 2, 3};
        int[] invertido = UtilidadesArrays.invertir(original);
        assertArrayEquals(new int[]{1, 2, 3}, original);
        assertEquals(3, invertido.length);
    }
}
