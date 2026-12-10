package com.florencia.puerto;

import com.florencia.modelo.Categoria;
import com.florencia.modelo.DatosProducto;
import com.florencia.modelo.Producto;
import java.util.List;

/** Operaciones administrativas de productos. */
public interface ProductoAdminOperations {
    List<Categoria> categorias();
    List<Producto> productosAdministrables();
    Producto guardarProducto(DatosProducto datos);
    void eliminarProducto(int id);
}
