package aula;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProductoTest {

    private Producto p;

    @BeforeEach
    void preparar() {
        p = new Producto("Teclado", 1000, 5);
    }

    @Test
    void precioNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Producto("X", -1, 5));
    }

    @Test
    void aumentarStock() {
        p.aumentarStock(3);
        assertEquals(8, p.getStock());
    }

    @Test
    void aumentarStockCero() {
        assertThrows(IllegalArgumentException.class, () -> p.aumentarStock(0));
        assertEquals(5, p.getStock());
    }

    @Test
    void vender() {
        assertTrue(p.vender(2));
        assertEquals(3, p.getStock());
    }

    @Test
    void venderTodo() {
        assertTrue(p.vender(5));
        assertEquals(0, p.getStock());
    }

    @Test
    void venderSinStockSuficiente() {
        assertFalse(p.vender(6));
        assertEquals(5, p.getStock());
    }

    @Test
    void venderCero() {
        assertThrows(IllegalArgumentException.class, () -> p.vender(0));
    }

    @Test
    void descuento() {
        p.aplicarDescuento(20);
        assertEquals(800, p.getPrecio());
    }

    @Test
    void descuentoCeroYCien() {
        p.aplicarDescuento(0);
        assertEquals(1000, p.getPrecio());
        p.aplicarDescuento(100);
        assertEquals(0, p.getPrecio());
    }

    @Test
    void descuentoNoValido() {
        assertThrows(IllegalArgumentException.class, () -> p.aplicarDescuento(-1));
        assertThrows(IllegalArgumentException.class, () -> p.aplicarDescuento(101));
        assertEquals(1000, p.getPrecio());
    }

    @Test
    void valorStock() {
        assertEquals(5000, p.valorStock());
    }
}
