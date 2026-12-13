package aula;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CalculadoraTest {

    private Calculadora c;

    @BeforeEach
    void preparar() {
        c = new Calculadora();
    }

    @Test
    void sumar() {
        assertEquals(10, c.sumar(4, 6));
        assertEquals(-8, c.sumar(-3, -5));
        assertEquals(2, c.sumar(5, -3));
        assertEquals(7, c.sumar(7, 0));
    }

    @Test
    void restar() {
        assertEquals(5, c.restar(8, 3));
        assertEquals(-5, c.restar(3, 8));
        assertEquals(2, c.restar(-3, -5));
        assertEquals(9, c.restar(9, 0));
    }

    @Test
    void multiplicar() {
        assertEquals(12, c.multiplicar(3, 4));
        assertEquals(-12, c.multiplicar(-3, 4));
        assertEquals(12, c.multiplicar(-3, -4));
        assertEquals(0, c.multiplicar(25, 0));
    }

    @Test
    void dividir() {
        assertEquals(4, c.dividir(12, 3));
        assertEquals(-4, c.dividir(-12, 3));
        assertEquals(0, c.dividir(0, 5));
    }

    @Test
    void divisionEntera() {
        assertEquals(3, c.dividir(7, 2));
    }

    @Test
    void dividirPorCero() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> c.dividir(10, 0));
        assertEquals("Divisor cero", ex.getMessage());
    }
}
