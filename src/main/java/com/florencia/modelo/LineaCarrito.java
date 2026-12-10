package com.florencia.modelo;

import java.math.BigDecimal;

/** Una línea del carrito: un ítem (producto + extras decorados) y su cantidad. */
public class LineaCarrito {

    private final ItemVendible item;
    private int cantidad;

    public LineaCarrito(ItemVendible item, int cantidad) {
        this.item = item;
        this.cantidad = cantidad;
    }

    public ItemVendible getItem() { return item; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public BigDecimal getSubtotal() {
        return item.getPrecio().multiply(BigDecimal.valueOf(cantidad));
    }

    /** Dos líneas son iguales si son el mismo producto con los mismos extras. */
    boolean mismaConfiguracion(ItemVendible otro) {
        return item.getProductoBase().getId() == otro.getProductoBase().getId()
                && item.getCodigosExtras().equals(otro.getCodigosExtras());
    }
}
