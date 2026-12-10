package com.florencia.modelo;

import com.florencia.observador.Sujeto;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Carrito de compras. Es el SUJETO del patrón OBSERVER: cada vez que cambia,
 * avisa a quienes lo observan (por ejemplo, el contador rosado de la cabecera).
 */
public class Carrito extends Sujeto<Carrito> {

    private final List<LineaCarrito> lineas = new ArrayList<>();

    public void agregar(ItemVendible item, int cantidad) {
        for (LineaCarrito l : lineas) {
            if (l.mismaConfiguracion(item)) {
                l.setCantidad(l.getCantidad() + cantidad);
                notificar(this);
                return;
            }
        }
        lineas.add(new LineaCarrito(item, cantidad));
        notificar(this);
    }

    public void cambiarCantidad(LineaCarrito linea, int nuevaCantidad) {
        if (nuevaCantidad <= 0) {
            lineas.remove(linea);
        } else {
            linea.setCantidad(nuevaCantidad);
        }
        notificar(this);
    }

    public void quitar(LineaCarrito linea) {
        lineas.remove(linea);
        notificar(this);
    }

    public void vaciar() {
        lineas.clear();
        notificar(this);
    }

    public List<LineaCarrito> getLineas() {
        return Collections.unmodifiableList(lineas);
    }

    public boolean estaVacio() {
        return lineas.isEmpty();
    }

    public int cantidadTotal() {
        int n = 0;
        for (LineaCarrito l : lineas) {
            n += l.getCantidad();
        }
        return n;
    }

    public BigDecimal subtotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (LineaCarrito l : lineas) {
            total = total.add(l.getSubtotal());
        }
        return total;
    }
}
