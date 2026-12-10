package com.florencia.puerto;

import com.florencia.modelo.Usuario;

/** Operaciones de autenticación y estado de sesión. */
public interface SesionOperations {
    Usuario iniciarSesion(String email, String clave);
    Usuario registrar(String nombre, String email, String telefono, String clave);
    void cerrarSesion();
    boolean haySesion();
    Usuario usuarioActual();
    boolean esAdmin();
}
