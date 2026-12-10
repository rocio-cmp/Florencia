package com.florencia.fabrica;

import com.florencia.modelo.Regalo;
import com.florencia.modelo.Producto;

public class RegaloCreator extends ProductoCreator {

    @Override
    protected Producto crearProducto() {
        return new Regalo();
    }
}
