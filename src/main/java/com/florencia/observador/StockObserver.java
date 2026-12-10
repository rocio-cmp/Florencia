package com.florencia.observador;

import com.florencia.modelo.DetallePedido;
import com.florencia.repositorio.ProductoRepository;

/**
 * Observador: devuelve el stock cuando se cancela un pedido.
 * (El descuento al crear el pedido ocurre dentro de la transacción de {@code PedidoRepository.guardar}.)
 */
public class StockObserver implements Observador<EventoPedido> {

    private final ProductoRepository productos;

    public StockObserver(ProductoRepository productos) {
        this.productos = productos;
    }

    @Override
    public void actualizar(EventoPedido evento) {
        if (evento.getTipo() != EventoPedido.Tipo.CANCELADO) {
            return;
        }
        for (DetallePedido d : evento.getPedido().getDetalles()) {
            productos.actualizarStock(d.getProductoId(), d.getCantidad());
        }
    }
}
