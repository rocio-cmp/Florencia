package com.florencia.repositorio;

import java.util.Set;

public interface FavoritoRepository {

    Set<Integer> idsPorUsuario(int usuarioId);

    void agregar(int usuarioId, int productoId);

    void quitar(int usuarioId, int productoId);
}
