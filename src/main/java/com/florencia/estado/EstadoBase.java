package com.florencia.estado;

import com.florencia.modelo.Pedido;

/** Comportamiento por defecto: ninguna transición está permitida. */
abstract class EstadoBase implements EstadoPedidoState {

    @Override
    public void avanzar(Pedido pedido) {
        throw new IllegalStateException("El pedido está '" + getEtiqueta() + "' y no puede avanzar.");
    }

    @Override
    public void cancelar(Pedido pedido) {
        throw new IllegalStateException("El pedido está '" + getEtiqueta() + "' y no puede cancelarse.");
    }

    @Override
    public boolean puedeCancelar() {
        return false;
    }

    @Override
    public boolean esFinal() {
        return false;
    }

    @Override
    public String toString() {
        return getEtiqueta();
    }
}
