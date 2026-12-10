
package com.florencia.controlador;

import com.florencia.puerto.CatalogoOperations;
import com.florencia.modelo.Categoria;
import com.florencia.modelo.Producto;
import java.util.List;

/**
 * CONTROLADOR: gestiona las operaciones del catálogo.
 * Recibe las solicitudes de la vista y utiliza la fachada
 * para obtener los datos.
 */
public class CatalogoController {

    private final CatalogoOperations fachada;

    public CatalogoController(CatalogoOperations fachada) {
        if (fachada == null) throw new IllegalArgumentException("La dependencia es obligatoria.");
        this.fachada = fachada;
    }

    // Obtener todas las categorías
    public List<Categoria> listarCategorias() {
        return fachada.categorias();
    }

    // Obtener todos los productos
    public List<Producto> listarProductos() {
        return fachada.productos();
    }

    // Obtener productos populares
    public List<Producto> listarPopulares(int cantidad) {
        return fachada.populares(cantidad);
    }

    // Buscar productos por nombre o texto
    public List<Producto> buscarProductos(String texto) {
        return fachada.buscar(texto);
    }

    // Filtrar productos por categoría
    public List<Producto> filtrarPorCategoria(int categoriaId) {
        return fachada.productosPorCategoria(categoriaId);
    }

    // Obtener los favoritos del usuario
    public List<Producto> listarFavoritos() {
        return fachada.favoritosDelUsuario();
    }

    public boolean esFavorito(Producto producto) {
        return fachada.esFavorito(producto);
    }

    public boolean alternarFavorito(Producto producto) {
        return fachada.alternarFavorito(producto);
    }

    public boolean suscribir(String email) {
        return fachada.suscribir(email);
    }
}
