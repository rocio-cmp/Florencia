package com.florencia.util;

/** Error técnico al acceder a la base de datos. */
public class RepositorioException extends RuntimeException {

    public RepositorioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
