package com.florencia.puerto;

import com.florencia.modelo.Pedido;
import com.florencia.observador.EventoPedido;
import com.florencia.observador.Observador;
import java.util.List;

/** Operaciones para consultar y gestionar pedidos. */
public interface PedidoOperations {
    List<Pedido> misPedidos();
    List<Pedido> todosLosPedidos();
    void cargarDetalle(Pedido pedido);
    void avanzarPedido(Pedido pedido);
    void cancelarPedido(Pedido pedido);
    void observarPedidos(Observador<EventoPedido> observador);
    void dejarDeObservarPedidos(Observador<EventoPedido> observador);
}
