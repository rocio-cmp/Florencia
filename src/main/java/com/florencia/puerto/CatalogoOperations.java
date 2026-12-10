package com.florencia.puerto;

import com.florencia.modelo.Categoria;
import com.florencia.modelo.Producto;
import java.util.List;

/** Operaciones de catálogo, favoritos y suscripción requeridas por la vista. */
public interface CatalogoOperations {
    List<Categoria> categorias();
    List<Producto> productos();
    List<Producto> populares(int cantidad);
    List<Producto> buscar(String texto);
    List<Producto> productosPorCategoria(int categoriaId);
    List<Producto> favoritosDelUsuario();
    boolean esFavorito(Producto producto);
    boolean alternarFavorito(Producto producto);
    boolean suscribir(String email);
}
