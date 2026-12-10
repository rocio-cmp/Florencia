package com.florencia.modelo;

/** Producto de tipo COMPOSICION. Redefine empaque y tiempo de preparación (polimorfismo). */
public class Composicion extends Producto {

    @Override
    public TipoProducto getTipo() { return TipoProducto.COMPOSICION; }

    @Override
    public String getEmpaque() { return "Base de espuma floral con cesta"; }

    @Override
    public int getTiempoPreparacionMin() { return 75; }
}
