package aula;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Cada caso no valido falla solo por una condicion
class ValidadorContrasenaTest {

    @Test
    void valida() {
        assertTrue(ValidadorContrasena.esValida("Abcdefg1"));
    }

    @Test
    void sieteCaracteres() {
        assertFalse(ValidadorContrasena.esValida("Abcdef1"));
    }

    @Test
    void sinMayuscula() {
        assertFalse(ValidadorContrasena.esValida("abcdefg1"));
    }

    @Test
    void sinMinuscula() {
        assertFalse(ValidadorContrasena.esValida("ABCDEFG1"));
    }

    @Test
    void sinDigito() {
        assertFalse(ValidadorContrasena.esValida("Abcdefgh"));
    }

    @Test
    void conEspacio() {
        assertFalse(ValidadorContrasena.esValida("Abcd efg1"));
    }

    @Test
    void nula() {
        assertFalse(ValidadorContrasena.esValida(null));
    }
}
