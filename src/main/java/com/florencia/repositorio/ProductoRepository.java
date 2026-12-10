package com.florencia.repositorio;

import com.florencia.modelo.Producto;
import java.util.List;

/**
 * Interfaz específica para productos (Principio de segregación de interfaces):
 * los servicios dependen de esta abstracción y no de JDBC (inversión de dependencias).
 */
public interface ProductoRepository {

    /** Solo productos activos (tienda). */
    List<Producto> listarActivos();

    /** Todos, incluidos los desactivados (administración). */
    List<Producto> listarTodos();

    List<Producto> listarPorCategoria(int categoriaId);

    List<Producto> listarPopulares(int limite);

    List<Producto> buscar(String texto);

    Producto buscarPorId(int id);

    /** Inserta si id == 0, actualiza en caso contrario. */
    Producto guardar(Producto producto);

    /** Baja lógica (activo = 0). */
    void eliminar(int id);

    /** Suma (o resta, si es negativo) unidades al stock. */
    void actualizarStock(int id, int delta);
}
