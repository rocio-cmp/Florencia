package com.florencia.modelo;

/** Producto de tipo CAJA. Redefine empaque y tiempo de preparación (polimorfismo). */
public class CajaFlores extends Producto {

    @Override
    public TipoProducto getTipo() { return TipoProducto.CAJA; }

    @Override
    public String getEmpaque() { return "Caja redonda de cartón rígido con tapa"; }

    @Override
    public int getTiempoPreparacionMin() { return 60; }
}
