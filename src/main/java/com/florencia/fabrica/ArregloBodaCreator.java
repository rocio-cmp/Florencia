package com.florencia.fabrica;

import com.florencia.modelo.ArregloBoda;
import com.florencia.modelo.Producto;

public class ArregloBodaCreator extends ProductoCreator {

    @Override
    protected Producto crearProducto() {
        return new ArregloBoda();
    }
}
