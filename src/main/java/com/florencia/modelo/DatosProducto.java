package com.florencia.modelo;

import java.math.BigDecimal;

/** Objeto de transferencia con los datos crudos de un producto (fila de BD o formulario). */
public class DatosProducto {

    public int id;
    public int categoriaId;
    public String nombre = "";
    public String descripcion = "";
    public BigDecimal precio = BigDecimal.ZERO;
    public int stock;
    public TipoProducto tipo = TipoProducto.RAMO;
    public Paleta paleta = Paleta.ROSA;
    public String imagen;
    public boolean popular;
    public boolean activo = true;
}
