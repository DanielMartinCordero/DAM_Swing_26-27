package com.club.rendimiento.datos;

import com.club.rendimiento.modelo.Club;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Guarda y carga los datos del club en un fichero binario (serialización Java)
 * para no perderlos al cerrar la aplicación.
 */
public class RepositorioDatos {

    private final File archivo;

    public RepositorioDatos(File archivo) {
        this.archivo = archivo;
    }

    public File getArchivo() {
        return archivo;
    }

    public boolean existe() {
        return archivo.exists();
    }

    public Club cargar() throws IOException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(archivo))) {
            return (Club) in.readObject();
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("El archivo de datos no tiene un formato válido.", e);
        }
    }

    public void guardar(Club club) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(archivo))) {
            out.writeObject(club);
        }
    }
}
