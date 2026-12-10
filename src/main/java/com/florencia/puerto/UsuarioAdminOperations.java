package com.florencia.puerto;

import com.florencia.modelo.Rol;
import com.florencia.modelo.Usuario;
import java.util.List;

/** Operaciones administrativas de usuarios y roles. */
public interface UsuarioAdminOperations {
    List<Usuario> usuariosAdministrables();
    Usuario crearUsuarioAdmin(String nombre, String email, String telefono, String clave, Rol rol);
    void cambiarRolUsuario(Usuario usuario, Rol rol);
}
