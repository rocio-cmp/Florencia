package com.florencia.modelo;

/** Producto de tipo REGALO. Redefine empaque y tiempo de preparación (polimorfismo). */
public class Regalo extends Producto {

    @Override
    public TipoProducto getTipo() { return TipoProducto.REGALO; }

    @Override
    public String getEmpaque() { return "Caja de regalo con globo y peluche"; }

    @Override
    public int getTiempoPreparacionMin() { return 30; }
}
