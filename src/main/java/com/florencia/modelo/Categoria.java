package com.florencia.modelo;

public class Categoria {

    private int id;
    private String nombre;
    private TipoProducto arteTipo = TipoProducto.RAMO;
    private Paleta artePaleta = Paleta.ROSA;

    public Categoria() {
    }

    public Categoria(int id, String nombre, TipoProducto arteTipo, Paleta artePaleta) {
        this.id = id;
        this.nombre = nombre;
        this.arteTipo = arteTipo;
        this.artePaleta = artePaleta;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public TipoProducto getArteTipo() { return arteTipo; }
    public void setArteTipo(TipoProducto arteTipo) { this.arteTipo = arteTipo; }
    public Paleta getArtePaleta() { return artePaleta; }
    public void setArtePaleta(Paleta artePaleta) { this.artePaleta = artePaleta; }

    @Override
    public String toString() {
        return nombre;
    }
}
