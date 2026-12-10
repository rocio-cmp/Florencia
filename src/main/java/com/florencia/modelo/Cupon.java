package com.florencia.modelo;

import java.math.BigDecimal;

public class Cupon {

    private int id;
    private String codigo;
    private BigDecimal porcentaje;
    private boolean soloPrimerPedido;
    private boolean activo;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public BigDecimal getPorcentaje() { return porcentaje; }
    public void setPorcentaje(BigDecimal porcentaje) { this.porcentaje = porcentaje; }
    public boolean isSoloPrimerPedido() { return soloPrimerPedido; }
    public void setSoloPrimerPedido(boolean soloPrimerPedido) { this.soloPrimerPedido = soloPrimerPedido; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
