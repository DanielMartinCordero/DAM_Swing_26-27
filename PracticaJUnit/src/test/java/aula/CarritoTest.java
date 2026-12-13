package aula;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class CarritoTest {

    private Carrito carrito;
    private Producto raton;
    private Producto monitor;

    @BeforeEach
    void preparar() {
        carrito = new Carrito();
        raton = new Producto("Raton", 2000, 5);       // 20 EUR
        monitor = new Producto("Monitor", 15000, 2);  // 150 EUR
    }

    @Test
    void carritoVacio() {
        assertTrue(carrito.estaVacio());
        assertEquals(0, carrito.total());
    }

    @Test
    void agregarProducto() {
        assertTrue(carrito.agregar(raton, 2));
        assertEquals(2, carrito.getCantidad(raton));
    }

    @Test
    void agregarDosVecesSumaCantidad() {
        carrito.agregar(raton, 2);
        carrito.agregar(raton, 1);
        assertEquals(3, carrito.getCantidad(raton));
    }

    @Test
    void agregarTodoElStock() {
        assertTrue(carrito.agregar(raton, 5));
    }

    @Test
    void agregarMasQueElStock() {
        assertFalse(carrito.agregar(raton, 6));
        assertTrue(carrito.estaVacio());
    }

    @Test
    void agregarSuperaStockSumando() {
        carrito.agregar(raton, 4);
        assertFalse(carrito.agregar(raton, 2));
        assertEquals(4, carrito.getCantidad(raton));
    }

    @Test
    void agregarCantidadCero() {
        assertThrows(IllegalArgumentException.class, () -> carrito.agregar(raton, 0));
    }

    @Test
    void agregarCantidadNegativa() {
        assertThrows(IllegalArgumentException.class, () -> carrito.agregar(raton, -1));
    }

    @Test
    void eliminarProducto() {
        carrito.agregar(raton, 1);
        carrito.agregar(monitor, 1);
        assertTrue(carrito.eliminar(raton));
        assertEquals(0, carrito.getCantidad(raton));
        assertEquals(15000, carrito.subtotal());
    }

    @Test
    void eliminarProductoQueNoEsta() {
        carrito.agregar(raton, 1);
        assertFalse(carrito.eliminar(monitor));
        assertEquals(2000, carrito.subtotal());
    }

    @Test
    void eliminarYQuedaVacio() {
        carrito.agregar(raton, 1);
        carrito.eliminar(raton);
        assertTrue(carrito.estaVacio());
    }

    @Test
    void subtotalVariosProductos() {
        carrito.agregar(raton, 2);
        carrito.agregar(monitor, 1);
        assertEquals(19000, carrito.subtotal());
    }

    @Test
    void totalSinDescuento() {
        carrito.agregar(raton, 4);
        assertEquals(8000, carrito.total());
    }

    @Test
    void totalConDescuento() {
        carrito.agregar(raton, 2);
        carrito.agregar(monitor, 1);
        assertEquals(17100, carrito.total());
    }

    @Test
    void pierdeDescuentoAlEliminar() {
        carrito.agregar(raton, 1);
        carrito.agregar(monitor, 1);
        assertEquals(15300, carrito.total());
        carrito.eliminar(monitor);
        assertEquals(2000, carrito.total());
    }

    // Subtotal y total esperado, alrededor de los 100 EUR
    @ParameterizedTest
    @CsvSource({"9999, 9999", "10000, 9000", "10001, 9000", "5000, 5000", "20000, 18000"})
    void umbralDescuento(int precio, int esperado) {
        Producto p = new Producto("Prueba", precio, 1);
        carrito.agregar(p, 1);
        assertEquals(esperado, carrito.total());
    }
}
