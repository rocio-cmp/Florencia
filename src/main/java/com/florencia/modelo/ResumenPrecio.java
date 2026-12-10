package com.florencia.modelo;

import java.math.BigDecimal;

/** Resultado del cálculo del carrito: subtotal, descuento, envío y total. */
public class ResumenPrecio {

    public final BigDecimal subtotal;
    public final BigDecimal descuento;
    public final BigDecimal envio;
    public final BigDecimal total;
    public final String etiquetaDescuento;
    public final Integer cuponId;
    public final String cuponCodigo;

    public ResumenPrecio(BigDecimal subtotal, BigDecimal descuento, BigDecimal envio,
                         String etiquetaDescuento, Integer cuponId, String cuponCodigo) {
        this.subtotal = subtotal;
        this.descuento = descuento;
        this.envio = envio;
        this.total = subtotal.subtract(descuento).add(envio);
        this.etiquetaDescuento = etiquetaDescuento;
        this.cuponId = cuponId;
        this.cuponCodigo = cuponCodigo;
    }
}
