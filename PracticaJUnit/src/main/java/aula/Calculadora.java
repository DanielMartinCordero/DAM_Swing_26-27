package aula;

public class Calculadora {

    public int sumar(int a, int b) { return a + b; }

    public int restar(int a, int b) { return a - b; }

    public int multiplicar(int a, int b) { return a * b; }

    public int dividir(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("Divisor cero");
        }
        return a / b;
    }
}
