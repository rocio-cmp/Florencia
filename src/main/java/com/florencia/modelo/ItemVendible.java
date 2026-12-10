package com.florencia.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Componente común del patrón DECORATOR.
 * Tanto un {@link Producto} simple como un producto con extras (tarjeta, peluche, etc.)
 * se usan a través de esta interfaz (Principio de sustitución de Liskov).
 */
public interface ItemVendible {

    String getDescripcion();

    BigDecimal getPrecio();

    /** Producto original que está debajo de todos los decoradores. */
    Producto getProductoBase();

    /** Códigos de los extras aplicados (TARJETA, PELUCHE...). */
    List<String> getCodigosExtras();
}
