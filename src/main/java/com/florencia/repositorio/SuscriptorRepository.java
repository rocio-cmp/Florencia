package com.florencia.repositorio;

public interface SuscriptorRepository {

    /** @return true si se registró, false si el correo ya estaba suscrito. */
    boolean registrar(String email);
}
