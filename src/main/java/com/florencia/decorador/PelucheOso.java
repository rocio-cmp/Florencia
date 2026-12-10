package com.florencia.decorador;

import com.florencia.modelo.ItemVendible;

public class PelucheOso extends ExtraDecorator {
    public PelucheOso(ItemVendible envuelto) {
        super(envuelto, ExtraTipo.PELUCHE);
    }
}
