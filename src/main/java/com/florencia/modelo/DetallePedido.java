package com.florencia.modelo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class DetallePedido {

    private int productoId;
    private String descripcion;
    private int cantidad;
    private BigDecimal precioUnitario;
    /** Códigos de extras (Decorator) aplicados a esta línea. */
    private List<String> extras = new ArrayList<>();

    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    public int getProductoId() { return productoId; }
    public void setProductoId(int productoId) { this.productoId = productoId; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }
    public List<String> getExtras() { return extras; }
    public void setExtras(List<String> extras) { this.extras = extras; }
}
