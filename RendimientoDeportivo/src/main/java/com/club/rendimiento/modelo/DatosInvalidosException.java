package com.club.rendimiento.modelo;

import java.util.List;

/**
 * Se lanza cuando los datos introducidos no superan la validación.
 * Puede agrupar varios errores para mostrarlos todos a la vez.
 */
public class DatosInvalidosException extends Exception {

    private static final long serialVersionUID = 1L;

    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }

    public DatosInvalidosException(List<String> errores) {
        super(String.join("\n", errores));
    }
}
