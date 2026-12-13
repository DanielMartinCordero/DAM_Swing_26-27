package aula;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GestorLoginTest {

    private GestorLogin gestor;

    @BeforeEach
    void preparar() {
        gestor = new GestorLogin("dani", "Clave123");
    }

    @Test
    void loginCorrecto() {
        assertTrue(gestor.login("dani", "Clave123"));
        assertTrue(gestor.isSesionIniciada());
    }

    @Test
    void loginIncorrecto() {
        assertFalse(gestor.login("dani", "mal"));
        assertFalse(gestor.isSesionIniciada());
        assertEquals(1, gestor.getIntentosFallidos());
    }

    @Test
    void dosFallosNoBloquean() {
        gestor.login("dani", "mal");
        gestor.login("dani", "mal");
        assertFalse(gestor.isBloqueado());
    }

    @Test
    void tresFallosBloquean() {
        gestor.login("dani", "mal");
        gestor.login("dani", "mal");
        gestor.login("dani", "mal");
        assertTrue(gestor.isBloqueado());
    }

    @Test
    void bloqueadoNoEntraConClaveBuena() {
        gestor.login("dani", "mal");
        gestor.login("dani", "mal");
        gestor.login("dani", "mal");
        assertFalse(gestor.login("dani", "Clave123"));
    }

    @Test
    void loginCorrectoReiniciaIntentos() {
        gestor.login("dani", "mal");
        gestor.login("dani", "mal");
        gestor.login("dani", "Clave123");
        assertEquals(0, gestor.getIntentosFallidos());
    }

    @Test
    void fallosNoSeguidosNoBloquean() {
        gestor.login("dani", "mal");
        gestor.login("dani", "mal");
        gestor.login("dani", "Clave123");
        gestor.login("dani", "mal");
        gestor.login("dani", "mal");
        assertFalse(gestor.isBloqueado());
    }

    @Test
    void cerrarSesion() {
        gestor.login("dani", "Clave123");
        gestor.cerrarSesion();
        assertFalse(gestor.isSesionIniciada());
    }
}
