package aula;

import java.util.ArrayList;

public class Alumno {

    private ArrayList<Double> notas = new ArrayList<>();

    public void agregarNota(double nota) {
        if (nota < 0 || nota > 10) {
            throw new IllegalArgumentException("Nota fuera de rango");
        }
        notas.add(nota);
    }

    public int numeroNotas() {
        return notas.size();
    }

    public double media() {
        if (notas.isEmpty()) {
            throw new IllegalStateException("No hay notas");
        }
        double suma = 0;
        for (double n : notas) {
            suma = suma + n;
        }
        return suma / notas.size();
    }

    public double maximo() {
        if (notas.isEmpty()) {
            throw new IllegalStateException("No hay notas");
        }
        double max = notas.get(0);
        for (double n : notas) {
            if (n > max) {
                max = n;
            }
        }
        return max;
    }

    public int aprobados() {
        int contador = 0;
        for (double n : notas) {
            if (n >= 5) {
                contador++;
            }
        }
        return contador;
    }

    public int suspensos() {
        int contador = 0;
        for (double n : notas) {
            if (n < 5) {
                contador++;
            }
        }
        return contador;
    }

    // Si no tiene notas devuelve false (no ha aprobado nada)
    public boolean todosAprobados() {
        if (notas.isEmpty()) {
            return false;
        }
        return suspensos() == 0;
    }
}
