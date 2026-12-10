package com.florencia.modelo;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

/**
 * Clase abstracta base de todos los productos.
 * Las subclases (Ramo, Monoramo, CajaFlores...) redefinen el comportamiento específico
 * (empaque y tiempo de preparación) sin que el resto del sistema tenga que saber de qué tipo es:
 * Principios Open/Closed y Liskov.
 */
public abstract class Producto implements ItemVendible {

    private int id;
    private int categoriaId;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private int stock;
    private Paleta paleta = Paleta.ROSA;
    private String imagen;
    private boolean popular;
    private boolean activo = true;

    public abstract TipoProducto getTipo();

    /** Cómo se entrega este tipo de producto. */
    public abstract String getEmpaque();

    /** Minutos que necesita el taller para prepararlo. */
    public abstract int getTiempoPreparacionMin();

    /** Copia los datos crudos dentro del objeto (lo usa la fábrica). */
    public void cargar(DatosProducto d) {
        this.id = d.id;
        this.categoriaId = d.categoriaId;
        this.nombre = d.nombre;
        this.descripcion = d.descripcion;
        this.precio = d.precio;
        this.stock = d.stock;
        this.paleta = d.paleta;
        this.imagen = d.imagen;
        this.popular = d.popular;
        this.activo = d.activo;
    }

    public DatosProducto aDatos() {
        DatosProducto d = new DatosProducto();
        d.id = id;
        d.categoriaId = categoriaId;
        d.nombre = nombre;
        d.descripcion = descripcion;
        d.precio = precio;
        d.stock = stock;
        d.tipo = getTipo();
        d.paleta = paleta;
        d.imagen = imagen;
        d.popular = popular;
        d.activo = activo;
        return d;
    }

    // ---- ItemVendible ----
    @Override
    public String getDescripcion() { return nombre; }

    @Override
    public BigDecimal getPrecio() { return precio; }

    @Override
    public Producto getProductoBase() { return this; }

    @Override
    public List<String> getCodigosExtras() { return Collections.emptyList(); }

    // ---- getters / setters ----
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCategoriaId() { return categoriaId; }
    public void setCategoriaId(int categoriaId) { this.categoriaId = categoriaId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDetalle() { return descripcion; }
    public void setDetalle(String descripcion) { this.descripcion = descripcion; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public Paleta getPaleta() { return paleta; }
    public void setPaleta(Paleta paleta) { this.paleta = paleta; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public boolean isPopular() { return popular; }
    public void setPopular(boolean popular) { this.popular = popular; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return nombre;
    }
}
