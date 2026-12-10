package com.florencia.modelo;

import java.time.LocalDate;

/** Datos que el cliente escribe en el formulario de finalizar pedido. */
public class DatosEntrega {

    public String receptor;
    public String telefono;
    public String direccion;
    public LocalDate fechaEntrega;
    public String mensajeTarjeta;
    public MetodoPago metodoPago = MetodoPago.TARJETA;
}
