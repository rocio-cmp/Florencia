
package com.florencia.controlador;

import com.florencia.puerto.PedidoOperations;
import com.florencia.modelo.Pedido;
import com.florencia.observador.EventoPedido;
import com.florencia.observador.Observador;
import java.util.List;

public class PedidoController {

    private final PedidoOperations fachada;

    public PedidoController(PedidoOperations fachada) {
        if (fachada == null) throw new IllegalArgumentException("La dependencia es obligatoria.");
        this.fachada = fachada;
    }

    public List<Pedido> listarMisPedidos() {
        return fachada.misPedidos();
    }

    public List<Pedido> listarTodosLosPedidos() {
        return fachada.todosLosPedidos();
    }

    public void cargarDetalle(Pedido pedido) {
        fachada.cargarDetalle(pedido);
    }

    public void avanzarPedido(Pedido pedido) {
        fachada.avanzarPedido(pedido);
    }

    public void cancelarPedido(Pedido pedido) {
        fachada.cancelarPedido(pedido);
    }

    public void observarPedidos(Observador<EventoPedido> observador) {
        fachada.observarPedidos(observador);
    }

    public void dejarDeObservarPedidos(Observador<EventoPedido> observador) {
        fachada.dejarDeObservarPedidos(observador);
    }
}
