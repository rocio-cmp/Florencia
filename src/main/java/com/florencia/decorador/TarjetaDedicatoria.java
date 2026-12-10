package com.florencia.decorador;

import com.florencia.modelo.ItemVendible;

public class TarjetaDedicatoria extends ExtraDecorator {
    public TarjetaDedicatoria(ItemVendible envuelto) {
        super(envuelto, ExtraTipo.TARJETA);
    }
}
