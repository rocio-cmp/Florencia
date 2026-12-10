package com.florencia.servicio;

import com.florencia.fabrica.ProductoCreator;
import com.florencia.modelo.Categoria;
import com.florencia.modelo.DatosProducto;
import com.florencia.modelo.Producto;
import com.florencia.repositorio.CategoriaRepository;
import com.florencia.repositorio.ProductoRepository;
import com.florencia.util.NegocioException;
import java.util.List;

/** Responsabilidad única: consultar y administrar el catálogo de productos. */
public class CatalogoService {

    private final CategoriaRepository categorias;
    private final ProductoRepository productos;

    public CatalogoService(CategoriaRepository categorias, ProductoRepository productos) {
        this.categorias = categorias;
        this.productos = productos;
    }

    public List<Categoria> categorias() { return categorias.listar(); }
    public List<Producto> populares(int limite) { return productos.listarPopulares(limite); }
    public List<Producto> todos() { return productos.listarActivos(); }
    public List<Producto> porCategoria(int categoriaId) { return productos.listarPorCategoria(categoriaId); }
    public List<Producto> administrables() { return productos.listarTodos(); }

    public List<Producto> buscar(String texto) {
        return texto == null || texto.trim().isEmpty() ? productos.listarActivos() : productos.buscar(texto);
    }

    public Producto buscarPorId(int id) { return productos.buscarPorId(id); }

    /** Crea el producto con la fábrica correspondiente a su tipo y lo guarda. */
    public Producto guardar(DatosProducto datos) {
        try {
            Producto producto = ProductoCreator.de(datos.tipo).crear(datos);
            return productos.guardar(producto);
        } catch (IllegalArgumentException e) {
            throw new NegocioException(e.getMessage());
        } catch (SecurityException e) {
            throw new NegocioException(e.getMessage());
        }
    }

    public void eliminar(int id) {
        try {
            productos.eliminar(id);
        } catch (SecurityException e) {
            throw new NegocioException(e.getMessage());
        }
    }
}
