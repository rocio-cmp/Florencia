package com.florencia.repositorio;

import com.florencia.modelo.Usuario;
import java.util.List;

public interface UsuarioRepository {

    Usuario buscarPorEmail(String email);

    Usuario guardar(Usuario usuario);

    List<Usuario> listarTodos();

    /** Cambia el rol de un usuario (CLIENTE / ADMIN). */
    void actualizarRol(int usuarioId, String rol);
}
