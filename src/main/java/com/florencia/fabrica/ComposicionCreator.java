package com.florencia.fabrica;

import com.florencia.modelo.Composicion;
import com.florencia.modelo.Producto;

public class ComposicionCreator extends ProductoCreator {

    @Override
    protected Producto crearProducto() {
        return new Composicion();
    }
}
