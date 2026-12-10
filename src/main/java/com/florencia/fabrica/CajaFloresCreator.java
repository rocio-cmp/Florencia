package com.florencia.fabrica;

import com.florencia.modelo.CajaFlores;
import com.florencia.modelo.Producto;

public class CajaFloresCreator extends ProductoCreator {

    @Override
    protected Producto crearProducto() {
        return new CajaFlores();
    }
}
