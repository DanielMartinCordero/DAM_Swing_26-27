package aula;

// El precio esta en centimos (1000 = 10,00 EUR)
public class Producto {

    private String nombre;
    private int precio;
    private int stock;

    public Producto(String nombre, int precio, int stock) {
        if (precio < 0) {
            throw new IllegalArgumentException("Precio negativo");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Stock negativo");
        }
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPrecio() {
        return precio;
    }

    public int getStock() {
        return stock;
    }

    public void aumentarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("Cantidad no valida");
        }
        stock = stock + cantidad;
    }

    // Si no hay stock suficiente devuelve false y no cambia nada
    public boolean vender(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("Cantidad no valida");
        }
        if (cantidad > stock) {
            return false;
        }
        stock = stock - cantidad;
        return true;
    }

    public void aplicarDescuento(int porcentaje) {
        if (porcentaje < 0 || porcentaje > 100) {
            throw new IllegalArgumentException("Descuento no valido");
        }
        precio = precio * (100 - porcentaje) / 100;
    }

    public int valorStock() {
        return precio * stock;
    }
}
