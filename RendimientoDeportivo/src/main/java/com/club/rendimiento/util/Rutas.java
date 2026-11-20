package com.club.rendimiento.util;

import java.io.File;

/**
 * Resuelve las rutas relativas del proyecto (fuentes/, imagenes/, datos_club.dat) aunque el programa
 * se ejecute con otro directorio de trabajo (por ejemplo, desde un proyecto padre de IntelliJ).
 *
 * Busca la carpeta raíz probando, en este orden: el directorio de trabajo, su subcarpeta
 * RendimientoDeportivo y las carpetas superiores a la ubicación de las clases compiladas (target/classes).
 */
public final class Rutas {

    private static final String MARCADOR = "imagenes";
    private static final File RAIZ = buscarRaiz();

    private Rutas() { }

    public static File raiz() {
        return RAIZ;
    }

    /** Convierte una ruta relativa del proyecto en un archivo absoluto. Las rutas absolutas no se tocan. */
    public static File archivo(String ruta) {
        if (ruta == null) return null;
        File f = new File(ruta);
        return f.isAbsolute() ? f : new File(RAIZ, ruta);
    }

    public static String ruta(String ruta) {
        File f = archivo(ruta);
        return f == null ? null : f.getPath();
    }

    private static File buscarRaiz() {
        File trabajo = new File(System.getProperty("user.dir")).getAbsoluteFile();
        if (new File(trabajo, MARCADOR).isDirectory()) return trabajo;
        File sub = new File(trabajo, "RendimientoDeportivo");
        if (new File(sub, MARCADOR).isDirectory()) return sub;
        try {
            File clases = new File(Rutas.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            for (File d = clases; d != null; d = d.getParentFile()) {
                if (new File(d, MARCADOR).isDirectory()) return d;
            }
        } catch (Exception ignorada) {
            // si no se puede determinar, se usa el directorio de trabajo
        }
        return trabajo;
    }
}
