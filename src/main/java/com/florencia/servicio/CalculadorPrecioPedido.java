package com.florencia.servicio;

import com.florencia.modelo.Carrito;
import com.florencia.modelo.Cupon;
import com.florencia.modelo.ResumenPrecio;
import com.florencia.modelo.Usuario;
import com.florencia.repositorio.CuponRepository;
import com.florencia.repositorio.PedidoRepository;
import com.florencia.util.NegocioException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Calcula subtotal, descuento por cupón y costo de envío del pedido. */
public class CalculadorPrecioPedido {
    private static final BigDecimal ENVIO = new BigDecimal("10.00");
    private static final BigDecimal MONTO_ENVIO_GRATIS = new BigDecimal("120.00");
    private final PedidoRepository pedidos;
    private final CuponRepository cupones;

    public CalculadorPrecioPedido(PedidoRepository pedidos, CuponRepository cupones) {
        this.pedidos = pedidos;
        this.cupones = cupones;
    }

    public ResumenPrecio calcular(Carrito carrito, Usuario usuario, String codigoCupon) {
        BigDecimal subtotal = carrito.subtotal();
        BigDecimal descuento = BigDecimal.ZERO;
        String etiqueta = "";
        Integer cuponId = null;
        String cuponCodigo = null;
        if (codigoCupon != null && !codigoCupon.trim().isEmpty()) {
            Cupon cupon = cupones.buscarPorCodigo(codigoCupon.trim().toUpperCase());
            if (cupon == null || !cupon.isActivo()) {
                throw new NegocioException("El cupón no existe o ya no está activo.");
            }
            if (cupon.isSoloPrimerPedido() && usuario != null
                    && pedidos.contarPorUsuario(usuario.getId()) > 0) {
                throw new NegocioException("Ese cupón es válido solo en tu primer pedido.");
            }
            descuento = subtotal.multiply(cupon.getPorcentaje())
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            etiqueta = "Cupón " + cupon.getCodigo() + " (-"
                    + cupon.getPorcentaje().stripTrailingZeros().toPlainString() + "%)";
            cuponId = cupon.getId();
            cuponCodigo = cupon.getCodigo();
        }
        BigDecimal baseEnvio = subtotal.subtract(descuento);
        BigDecimal envio = baseEnvio.compareTo(MONTO_ENVIO_GRATIS) >= 0 ? BigDecimal.ZERO : ENVIO;
        return new ResumenPrecio(subtotal, descuento, envio, etiqueta, cuponId, cuponCodigo);
    }
}
