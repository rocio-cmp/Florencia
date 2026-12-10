package com.florencia.modelo;

/** Producto de tipo RAMO. Redefine empaque y tiempo de preparación (polimorfismo). */
public class Ramo extends Producto {

    @Override
    public TipoProducto getTipo() { return TipoProducto.RAMO; }

    @Override
    public String getEmpaque() { return "Papel kraft rosado con lazo de satén"; }

    @Override
    public int getTiempoPreparacionMin() { return 45; }
}
