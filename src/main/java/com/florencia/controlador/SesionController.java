
package com.florencia.controlador;

import com.florencia.puerto.SesionOperations;
import com.florencia.modelo.Usuario;

/**
 * CONTROLADOR: administra las acciones relacionadas
 * con el inicio, registro y cierre de sesión.
 */
public class SesionController {

    private final SesionOperations fachada;

    public SesionController(SesionOperations fachada) {
        if (fachada == null) throw new IllegalArgumentException("La dependencia es obligatoria.");
        this.fachada = fachada;
    }

    public Usuario iniciarSesion(String email, String clave) {
        return fachada.iniciarSesion(email, clave);
    }

    public Usuario registrar(
            String nombre,
            String email,
            String telefono,
            String clave) {

        return fachada.registrar(nombre, email, telefono, clave);
    }

    public void cerrarSesion() {
        fachada.cerrarSesion();
    }

    public boolean haySesion() {
        return fachada.haySesion();
    }

    public Usuario usuarioActual() {
        return fachada.usuarioActual();
    }

    public boolean esAdministrador() {
        return fachada.esAdmin();
    }
}
