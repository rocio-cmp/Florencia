package com.florencia.fabrica;

import com.florencia.modelo.Ramo;
import com.florencia.modelo.Producto;

public class RamoCreator extends ProductoCreator {

    @Override
    protected Producto crearProducto() {
        return new Ramo();
    }
}
