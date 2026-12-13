package aula;

public class UtilidadesArrays {

    public static int maximo(int[] datos) {
        if (datos == null || datos.length == 0) {
            throw new IllegalArgumentException("Array vacio");
        }
        int max = datos[0];
        for (int i = 1; i < datos.length; i++) {
            if (datos[i] > max) {
                max = datos[i];
            }
        }
        return max;
    }

    public static double media(int[] datos) {
        if (datos == null || datos.length == 0) {
            throw new IllegalArgumentException("Array vacio");
        }
        int suma = 0;
        for (int i = 0; i < datos.length; i++) {
            suma = suma + datos[i];
        }
        return (double) suma / datos.length;
    }

    public static int contarPares(int[] datos) {
        if (datos == null) {
            throw new IllegalArgumentException("Array null");
        }
        int pares = 0;
        for (int i = 0; i < datos.length; i++) {
            if (datos[i] % 2 == 0) {
                pares++;
            }
        }
        return pares;
    }

    // Devuelve un array nuevo, el original no se cambia
    public static int[] invertir(int[] datos) {
        if (datos == null) {
            throw new IllegalArgumentException("Array null");
        }
        int[] resultado = new int[datos.length];
        for (int i = 0; i < datos.length; i++) {
            resultado[i] = datos[datos.length - 1 - i];
        }
        return resultado;
    }
}
