package com.florencia.modelo;

/** Tipos de producto que vende la florería (coinciden con el ENUM de la BD). */
public enum TipoProducto {
    RAMO("Ramo"),
    MONORAMO("Monoramo"),
    CAJA("Flores en caja"),
    COMPOSICION("Composición"),
    BODA("Boda"),
    REGALO("Regalo");

    private final String etiqueta;

    TipoProducto(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
