package com.florencia.servicio;

import com.florencia.modelo.DatosEntrega;
import com.florencia.util.NegocioException;
import java.time.LocalDate;

/** Valida exclusivamente los datos ingresados para la entrega de un pedido. */
public class ValidadorEntrega {

    public void validar(DatosEntrega d) {
        if (d == null || d.receptor == null || d.receptor.trim().length() < 3) {
            throw new NegocioException("Escribe el nombre de quien recibe el pedido.");
        }
        if (d.telefono == null || !d.telefono.trim().matches("[0-9+ ]{7,15}")) {
            throw new NegocioException("Escribe un teléfono de contacto válido (solo números).");
        }
        if (d.direccion == null || d.direccion.trim().length() < 8) {
            throw new NegocioException("Escribe una dirección de entrega completa.");
        }
        if (d.fechaEntrega == null || d.fechaEntrega.isBefore(LocalDate.now())) {
            throw new NegocioException("La fecha de entrega no puede ser anterior a hoy.");
        }
        if (d.mensajeTarjeta != null && d.mensajeTarjeta.length() > 250) {
            throw new NegocioException("El mensaje de la tarjeta no puede superar 250 caracteres.");
        }
    }
}
