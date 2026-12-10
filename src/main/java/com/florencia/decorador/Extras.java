package com.florencia.decorador;

import com.florencia.modelo.ItemVendible;
import java.util.Collection;

/** Utilidad para aplicar varios decoradores en cadena sobre un producto. */
public final class Extras {

    private Extras() {
    }

    public static ItemVendible aplicar(ItemVendible base, Collection<ExtraTipo> extras) {
        ItemVendible resultado = base;
        for (ExtraTipo extra : extras) {
            resultado = extra.envolver(resultado);
        }
        return resultado;
    }
}
