package com.florencia.modelo;

/** Producto de tipo BODA. Redefine empaque y tiempo de preparación (polimorfismo). */
public class ArregloBoda extends Producto {

    @Override
    public TipoProducto getTipo() { return TipoProducto.BODA; }

    @Override
    public String getEmpaque() { return "Bouquet atado a mano con cinta de seda"; }

    @Override
    public int getTiempoPreparacionMin() { return 240; }
}
