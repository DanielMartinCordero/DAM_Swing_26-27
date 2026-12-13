package aula;

import java.util.ArrayList;

// Importes en centimos. Desde 10000 (100 EUR) se aplica un 10 % de descuento
public class Carrito {

    // En la posicion i de cada lista estan el producto y su cantidad
    private ArrayList<Producto> productos = new ArrayList<>();
    private ArrayList<Integer> cantidades = new ArrayList<>();

    // Devuelve false si no hay stock suficiente
    public boolean agregar(Producto producto, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("Cantidad no valida");
        }
        int posicion = productos.indexOf(producto);
        if (posicion == -1) {
            if (cantidad > producto.getStock()) {
                return false;
            }
            productos.add(producto);
            cantidades.add(cantidad);
        } else {
            int nuevaCantidad = cantidades.get(posicion) + cantidad;
            if (nuevaCantidad > producto.getStock()) {
                return false;
            }
            cantidades.set(posicion, nuevaCantidad);
        }
        return true;
    }

    // Devuelve false si el producto no estaba en el carrito
    public boolean eliminar(Producto producto) {
        int posicion = productos.indexOf(producto);
        if (posicion == -1) {
            return false;
        }
        productos.remove(posicion);
        cantidades.remove(posicion);
        return true;
    }

    public int getCantidad(Producto producto) {
        int posicion = productos.indexOf(producto);
        if (posicion == -1) {
            return 0;
        }
        return cantidades.get(posicion);
    }

    public boolean estaVacio() {
        return productos.isEmpty();
    }

    public int subtotal() {
        int suma = 0;
        for (int i = 0; i < productos.size(); i++) {
            suma = suma + productos.get(i).getPrecio() * cantidades.get(i);
        }
        return suma;
    }

    public int total() {
        int subtotal = subtotal();
        if (subtotal >= 10000) {
            return subtotal * 90 / 100;
        }
        return subtotal;
    }
}
