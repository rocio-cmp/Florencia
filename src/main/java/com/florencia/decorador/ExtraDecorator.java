package com.florencia.decorador;

import com.florencia.modelo.ItemVendible;
import com.florencia.modelo.Producto;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Patrón DECORATOR (estructural).
 * Envuelve un {@link ItemVendible} y le suma un extra (nombre + precio)
 * sin modificar la clase Producto (Open/Closed).
 */
public abstract class ExtraDecorator implements ItemVendible {

    protected final ItemVendible envuelto;
    private final ExtraTipo tipo;

    protected ExtraDecorator(ItemVendible envuelto, ExtraTipo tipo) {
        this.envuelto = envuelto;
        this.tipo = tipo;
    }

    public ExtraTipo getTipo() {
        return tipo;
    }

    @Override
    public String getDescripcion() {
        return envuelto.getDescripcion() + " + " + tipo.getNombre();
    }

    @Override
    public BigDecimal getPrecio() {
        return envuelto.getPrecio().add(tipo.getPrecio());
    }

    @Override
    public Producto getProductoBase() {
        return envuelto.getProductoBase();
    }

    @Override
    public List<String> getCodigosExtras() {
        List<String> codigos = new ArrayList<>(envuelto.getCodigosExtras());
        codigos.add(tipo.name());
        return codigos;
    }
}
