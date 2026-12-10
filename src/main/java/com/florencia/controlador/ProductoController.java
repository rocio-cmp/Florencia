package com.florencia.controlador;

import com.florencia.puerto.ProductoAdminOperations;
import com.florencia.modelo.Categoria;
import com.florencia.modelo.DatosProducto;
import com.florencia.modelo.Producto;
import java.util.List;

/** Controlador MVC para las operaciones de administración del catálogo. */
public class ProductoController {
    private final ProductoAdminOperations fachada;

    public ProductoController(ProductoAdminOperations fachada) {
        if (fachada == null) throw new IllegalArgumentException("La fachada es obligatoria.");
        if (fachada == null) throw new IllegalArgumentException("La dependencia es obligatoria.");
        this.fachada = fachada;
    }

    public List<Categoria> listarCategorias() { return fachada.categorias(); }
    public List<Producto> listarProductosAdministrables() { return fachada.productosAdministrables(); }
    public Producto guardar(DatosProducto datos) { return fachada.guardarProducto(datos); }
    public void desactivar(int id) { fachada.eliminarProducto(id); }
}
