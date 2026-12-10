package com.florencia.decorador;

import com.florencia.modelo.ItemVendible;

public class EnvoltorioPremium extends ExtraDecorator {
    public EnvoltorioPremium(ItemVendible envuelto) {
        super(envuelto, ExtraTipo.ENVOLTORIO);
    }
}
