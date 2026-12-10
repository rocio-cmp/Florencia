package com.florencia.servicio;

import com.florencia.repositorio.FavoritoRepository;
import java.util.HashSet;
import java.util.Set;

/** Responsabilidad única: favoritos del usuario con sesión (con caché en memoria). */
public class FavoritosService {

    private final FavoritoRepository repositorio;
    private Set<Integer> cache = new HashSet<>();

    public FavoritosService(FavoritoRepository repositorio) {
        this.repositorio = repositorio;
    }

    /** Carga los favoritos guardados del usuario que acaba de iniciar sesión. */
    public void cargar(int usuarioId) {
        cache = new HashSet<>(repositorio.idsPorUsuario(usuarioId));
    }

    /** Olvida los favoritos en memoria (cierre de sesión o usuario nuevo). */
    public void limpiar() {
        cache = new HashSet<>();
    }

    public boolean esFavorito(int productoId) {
        return cache.contains(productoId);
    }

    /** @return true si quedó como favorito, false si se quitó. */
    public boolean alternar(int usuarioId, int productoId) {
        if (cache.remove(productoId)) {
            repositorio.quitar(usuarioId, productoId);
            return false;
        }
        cache.add(productoId);
        repositorio.agregar(usuarioId, productoId);
        return true;
    }
}
