package com.florencia.observador;

import com.florencia.modelo.Pedido;

/** Evento que publica el servicio de pedidos. */
public class EventoPedido {

    public enum Tipo { CREADO, ESTADO_CAMBIADO, CANCELADO }

    private final Pedido pedido;
    private final Tipo tipo;
    private final String estadoAnterior;

    public EventoPedido(Pedido pedido, Tipo tipo, String estadoAnterior) {
        this.pedido = pedido;
        this.tipo = tipo;
        this.estadoAnterior = estadoAnterior;
    }

    public Pedido getPedido() { return pedido; }
    public Tipo getTipo() { return tipo; }
    public String getEstadoAnterior() { return estadoAnterior; }
}
