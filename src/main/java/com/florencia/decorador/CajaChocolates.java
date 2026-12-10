package com.florencia.decorador;

import com.florencia.modelo.ItemVendible;

public class CajaChocolates extends ExtraDecorator {
    public CajaChocolates(ItemVendible envuelto) {
        super(envuelto, ExtraTipo.CHOCOLATES);
    }
}
