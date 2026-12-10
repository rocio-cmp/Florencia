package com.florencia.repositorio;

import com.florencia.modelo.Pedido;
import java.util.List;

public interface PedidoRepository {

    /** Guarda el pedido con sus detalles y extras y descuenta el stock, todo en una sola transacción. */
    Pedido guardar(Pedido pedido);

    List<Pedido> listarPorUsuario(int usuarioId);

    List<Pedido> listarTodos();

    /** Carga las líneas (detalle_pedido + detalle_extra) del pedido. */
    void cargarDetalle(Pedido pedido);

    void actualizarEstado(int pedidoId, String codigoEstado);

    void registrarHistorial(int pedidoId, String codigoEstado, String nota);

    int contarPorUsuario(int usuarioId);
}
