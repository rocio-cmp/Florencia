package com.florencia.modelo;

/** Producto de tipo MONORAMO. Redefine empaque y tiempo de preparación (polimorfismo). */
public class Monoramo extends Producto {

    @Override
    public TipoProducto getTipo() { return TipoProducto.MONORAMO; }

    @Override
    public String getEmpaque() { return "Papel de seda con cinta"; }

    @Override
    public int getTiempoPreparacionMin() { return 30; }
}
