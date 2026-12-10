
package com.florencia.controlador;

import com.florencia.modelo.LineaCarrito;
import com.florencia.decorador.ExtraTipo;
import com.florencia.modelo.ResumenPrecio;
import com.florencia.puerto.CarritoOperations;
import com.florencia.modelo.DatosEntrega;
import com.florencia.modelo.Pedido;
import com.florencia.modelo.Producto;
import com.florencia.modelo.Carrito;
import java.util.Collection;

public class CarritoController {

    private final CarritoOperations fachada;

    public CarritoController(CarritoOperations fachada) {
        if (fachada == null) throw new IllegalArgumentException("La dependencia es obligatoria.");
        this.fachada = fachada;
    }

    public Carrito obtenerCarrito() {
        return fachada.getCarrito();
    }

    public void agregarProducto(Producto producto) {
        fachada.agregarAlCarrito(producto);
    }

    public void agregarProducto(
            Producto producto,
            Collection<ExtraTipo> extras,
            int cantidad) {

        fachada.agregarAlCarrito(producto, extras, cantidad);
    }
    
    public void cambiarCantidad(LineaCarrito linea, int cantidad) {
        fachada.getCarrito().cambiarCantidad(linea, cantidad);
    }

    public void quitarProducto(LineaCarrito linea) {
        fachada.getCarrito().quitar(linea);
    }

    public ResumenPrecio calcularResumen(String cupon) {
        return fachada.calcularResumen(cupon);
    }

    public Pedido confirmarPedido(DatosEntrega datos, String cupon) {
        return fachada.confirmarPedido(datos, cupon);
    }

    public Pedido pagarYConfirmar(
            DatosEntrega datos,
            String cupon,
            String numeroTarjeta,
            String vencimiento,
            String cvv,
            String titular) {

        return fachada.pagarYConfirmar(
                datos, cupon, numeroTarjeta,
                vencimiento, cvv, titular);
    }
}
