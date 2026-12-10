package com.florencia.observador;

import com.florencia.modelo.Pedido;
import com.florencia.repositorio.PedidoRepository;

/** Observador: guarda cada cambio de estado en la tabla historial_pedido. */
public class BitacoraObserver implements Observador<EventoPedido> {

    private final PedidoRepository pedidos;

    public BitacoraObserver(PedidoRepository pedidos) {
        this.pedidos = pedidos;
    }

    @Override
    public void actualizar(EventoPedido evento) {
        Pedido p = evento.getPedido();
        String nota;
        switch (evento.getTipo()) {
            case CREADO:  nota = "Pedido registrado"; break;
            case CANCELADO: nota = "Cancelado desde " + evento.getEstadoAnterior(); break;
            default: nota = "Cambió de " + evento.getEstadoAnterior() + " a " + p.getEstado().getCodigo();
        }
        pedidos.registrarHistorial(p.getId(), p.getEstado().getCodigo(), nota);
    }
}
