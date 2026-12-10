package com.florencia.controlador;

import com.florencia.puerto.UsuarioAdminOperations;
import com.florencia.modelo.Rol;
import com.florencia.modelo.Usuario;
import java.util.List;

/** Controlador MVC para la administración de cuentas y roles. */
public class UsuarioController {
    private final UsuarioAdminOperations fachada;

    public UsuarioController(UsuarioAdminOperations fachada) {
        if (fachada == null) throw new IllegalArgumentException("La fachada es obligatoria.");
        if (fachada == null) throw new IllegalArgumentException("La dependencia es obligatoria.");
        this.fachada = fachada;
    }

    public List<Usuario> listar() { return fachada.usuariosAdministrables(); }

    public Usuario crear(String nombre, String email, String telefono, String clave, Rol rol) {
        return fachada.crearUsuarioAdmin(nombre, email, telefono, clave, rol);
    }

    public void cambiarRol(Usuario usuario, Rol rol) {
        fachada.cambiarRolUsuario(usuario, rol);
    }
}
