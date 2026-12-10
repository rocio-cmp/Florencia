package com.florencia.servicio;

import com.florencia.decorador.ExtraTipo;
import com.florencia.modelo.Carrito;
import com.florencia.modelo.LineaCarrito;
import com.florencia.modelo.ResumenPrecio;
import com.florencia.modelo.DatosEntrega;
import com.florencia.modelo.DetallePedido;
import com.florencia.modelo.Pedido;
import com.florencia.modelo.Producto;
import com.florencia.modelo.Usuario;
import com.florencia.observador.EventoPedido;
import com.florencia.observador.Sujeto;
import com.florencia.repositorio.PedidoRepository;
import com.florencia.repositorio.ProductoRepository;
import com.florencia.util.NegocioException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lógica de pedidos. Es SUJETO del patrón Observer (publica {@link EventoPedido})
 * calcula precios con {@link CalculadorPrecioPedido} y usa State para cambiar el estado.
 */
public class PedidoService extends Sujeto<EventoPedido> {

    private final PedidoRepository pedidos;
    private final ProductoRepository productos;
    private final CalculadorPrecioPedido calculadorPrecio;
    private final ValidadorEntrega validadorEntrega;

    public PedidoService(PedidoRepository pedidos, ProductoRepository productos,
                         CalculadorPrecioPedido calculadorPrecio, ValidadorEntrega validadorEntrega) {
        this.pedidos = pedidos;
        this.productos = productos;
        this.calculadorPrecio = calculadorPrecio;
        this.validadorEntrega = validadorEntrega;
    }

    // ------------------------------------------------------------ precios
    public ResumenPrecio calcular(Carrito carrito, Usuario usuario, String codigoCupon) {
        return calculadorPrecio.calcular(carrito, usuario, codigoCupon);
    }

    // ------------------------------------------------------------ crear
    public Pedido confirmar(Carrito carrito, Usuario usuario, DatosEntrega datos, String codigoCupon) {
        if (usuario == null) {
            throw new NegocioException("Inicia sesión para finalizar tu pedido.");
        }
        if (carrito.estaVacio()) {
            throw new NegocioException("Tu carrito está vacío.");
        }
        validadorEntrega.validar(datos);

        Pedido pedido = new Pedido();
        for (LineaCarrito linea : carrito.getLineas()) {
            Producto p = productos.buscarPorId(linea.getItem().getProductoBase().getId());
            if (p == null || !p.isActivo()) {
                throw new NegocioException("El producto '" + linea.getItem().getProductoBase().getNombre()
                        + "' ya no está disponible.");
            }
            if (p.getStock() < linea.getCantidad()) {
                throw new NegocioException("Stock insuficiente de '" + p.getNombre() + "' (quedan " + p.getStock() + ").");
            }
            DetallePedido d = new DetallePedido();
            d.setProductoId(p.getId());
            d.setDescripcion(linea.getItem().getDescripcion());
            d.setCantidad(linea.getCantidad());
            d.setPrecioUnitario(linea.getItem().getPrecio());
            d.setExtras(new ArrayList<>(linea.getItem().getCodigosExtras()));
            pedido.getDetalles().add(d);
        }

        ResumenPrecio resumen = calcular(carrito, usuario, codigoCupon);
        pedido.setUsuarioId(usuario.getId());
        pedido.setClienteNombre(usuario.getNombre());
        pedido.setCuponId(resumen.cuponId);
        pedido.setCuponCodigo(resumen.cuponCodigo);
        pedido.setReceptor(datos.receptor.trim());
        pedido.setTelefono(datos.telefono.trim());
        pedido.setDireccion(datos.direccion.trim());
        pedido.setFechaEntrega(datos.fechaEntrega);
        pedido.setMensajeTarjeta(datos.mensajeTarjeta == null || datos.mensajeTarjeta.trim().isEmpty()
                ? null : datos.mensajeTarjeta.trim());
        pedido.setMetodoPago(datos.metodoPago);
        pedido.setSubtotal(resumen.subtotal);
        pedido.setDescuento(resumen.descuento);
        pedido.setEnvio(resumen.envio);
        pedido.setTotal(resumen.total);

        pedidos.guardar(pedido);
        notificar(new EventoPedido(pedido, EventoPedido.Tipo.CREADO, null));
        return pedido;
    }


    // ------------------------------------------------------------ consultas
    public List<Pedido> pedidosDe(Usuario usuario) {
        return pedidos.listarPorUsuario(usuario.getId());
    }

    public List<Pedido> todos() {
        return pedidos.listarTodos();
    }

    public void cargarDetalle(Pedido pedido) {
        pedidos.cargarDetalle(pedido);
    }

    // ------------------------------------------------------------ estados (State)
    public void avanzar(Pedido pedido) {
        String anterior = pedido.getEstado().getCodigo();
        try {
            pedido.avanzar();
        } catch (IllegalStateException e) {
            throw new NegocioException(e.getMessage());
        }
        pedidos.actualizarEstado(pedido.getId(), pedido.getEstado().getCodigo());
        notificar(new EventoPedido(pedido, EventoPedido.Tipo.ESTADO_CAMBIADO, anterior));
    }

    public void cancelar(Pedido pedido) {
        String anterior = pedido.getEstado().getCodigo();
        if (pedido.getDetalles().isEmpty()) {
            pedidos.cargarDetalle(pedido);   // el observador de stock necesita las líneas
        }
        try {
            pedido.cancelar();
        } catch (IllegalStateException e) {
            throw new NegocioException(e.getMessage());
        }
        pedidos.actualizarEstado(pedido.getId(), pedido.getEstado().getCodigo());
        notificar(new EventoPedido(pedido, EventoPedido.Tipo.CANCELADO, anterior));
    }

    /** Texto legible de los extras de una línea. */
    public static String nombreExtra(String codigo) {
        return ExtraTipo.valueOf(codigo).getNombre();
    }
}
