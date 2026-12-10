package com.florencia.util;

/** Error de regla de negocio (mensaje pensado para mostrarse al usuario). */
public class NegocioException extends RuntimeException {

    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
