package com.florencia.modelo;

public enum MetodoPago {
    TARJETA("Tarjeta de crédito / débito"),
    YAPE_PLIN("Yape / Plin"),
    EFECTIVO("Efectivo contra entrega");

    private final String etiqueta;

    MetodoPago(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
