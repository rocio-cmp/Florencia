package com.florencia.puerto;

import com.florencia.decorador.ExtraTipo;
import com.florencia.modelo.ResumenPrecio;
import com.florencia.modelo.DatosEntrega;
import com.florencia.modelo.Pedido;
import com.florencia.modelo.Producto;
import com.florencia.modelo.Carrito;
import java.util.Collection;

/** Operaciones que el controlador necesita para gestionar el carrito y la compra. */
public interface CarritoOperations {
    Carrito getCarrito();
    void agregarAlCarrito(Producto producto);
    void agregarAlCarrito(Producto producto, Collection<ExtraTipo> extras, int cantidad);
    ResumenPrecio calcularResumen(String cupon);
    Pedido confirmarPedido(DatosEntrega datos, String cupon);
    Pedido pagarYConfirmar(DatosEntrega datos, String cupon, String numeroTarjeta,
            String vencimiento, String cvv, String titular);
}
