package com.florencia.decorador;

import com.florencia.modelo.ItemVendible;
import java.math.BigDecimal;
import java.util.function.Function;

/**
 * Catálogo de extras que el cliente puede añadir a un producto.
 * Cada extra sabe construir su decorador (fábrica de decoradores).
 */
public enum ExtraTipo {
    TARJETA("Tarjeta con dedicatoria", "5.00", TarjetaDedicatoria::new),
    ENVOLTORIO("Envoltorio premium", "12.00", EnvoltorioPremium::new),
    CHOCOLATES("Caja de chocolates", "25.00", CajaChocolates::new),
    PELUCHE("Osito de peluche", "35.00", PelucheOso::new);

    private final String nombre;
    private final BigDecimal precio;
    private final Function<ItemVendible, ExtraDecorator> constructor;

    ExtraTipo(String nombre, String precio, Function<ItemVendible, ExtraDecorator> constructor) {
        this.nombre = nombre;
        this.precio = new BigDecimal(precio);
        this.constructor = constructor;
    }

    public String getNombre() { return nombre; }
    public BigDecimal getPrecio() { return precio; }

    public ExtraDecorator envolver(ItemVendible base) {
        return constructor.apply(base);
    }
}
