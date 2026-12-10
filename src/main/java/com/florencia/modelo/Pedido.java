package com.florencia.modelo;

import com.florencia.estado.EstadoPedidoState;
import com.florencia.estado.EstadoPendiente;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Pedido de un cliente. Es el CONTEXTO del patrón STATE: delega en su
 * {@link EstadoPedidoState} actual qué transiciones están permitidas.
 */
public class Pedido {

    private int id;
    private int usuarioId;
    private String clienteNombre;
    private Integer cuponId;
    private String cuponCodigo;
    private LocalDateTime fecha = LocalDateTime.now();
    private LocalDate fechaEntrega;
    private EstadoPedidoState estado = new EstadoPendiente();
    private String receptor;
    private String telefono;
    private String direccion;
    private String mensajeTarjeta;
    private MetodoPago metodoPago;
    private BigDecimal subtotal = BigDecimal.ZERO;
    private BigDecimal descuento = BigDecimal.ZERO;
    private BigDecimal envio = BigDecimal.ZERO;
    private BigDecimal total = BigDecimal.ZERO;
    private List<DetallePedido> detalles = new ArrayList<>();

    // ---- comportamiento delegado al estado ----
    public void avanzar() { estado.avanzar(this); }
    public void cancelar() { estado.cancelar(this); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }
    public Integer getCuponId() { return cuponId; }
    public void setCuponId(Integer cuponId) { this.cuponId = cuponId; }
    public String getCuponCodigo() { return cuponCodigo; }
    public void setCuponCodigo(String cuponCodigo) { this.cuponCodigo = cuponCodigo; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public LocalDate getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDate fechaEntrega) { this.fechaEntrega = fechaEntrega; }
    public EstadoPedidoState getEstado() { return estado; }
    public void setEstado(EstadoPedidoState estado) { this.estado = estado; }
    public String getReceptor() { return receptor; }
    public void setReceptor(String receptor) { this.receptor = receptor; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getMensajeTarjeta() { return mensajeTarjeta; }
    public void setMensajeTarjeta(String mensajeTarjeta) { this.mensajeTarjeta = mensajeTarjeta; }
    public MetodoPago getMetodoPago() { return metodoPago; }
    public void setMetodoPago(MetodoPago metodoPago) { this.metodoPago = metodoPago; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public BigDecimal getDescuento() { return descuento; }
    public void setDescuento(BigDecimal descuento) { this.descuento = descuento; }
    public BigDecimal getEnvio() { return envio; }
    public void setEnvio(BigDecimal envio) { this.envio = envio; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public List<DetallePedido> getDetalles() { return detalles; }
    public void setDetalles(List<DetallePedido> detalles) { this.detalles = detalles; }
}
