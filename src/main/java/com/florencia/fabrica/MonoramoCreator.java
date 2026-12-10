package com.florencia.fabrica;

import com.florencia.modelo.Monoramo;
import com.florencia.modelo.Producto;

public class MonoramoCreator extends ProductoCreator {

    @Override
    protected Producto crearProducto() {
        return new Monoramo();
    }
}
