package com.florencia.servicio;

import com.florencia.modelo.MetodoPago;
import com.florencia.util.NegocioException;
import java.time.YearMonth;

/**
 * Pasarela de pago SIMULADA: valida los datos y "aprueba" el cobro.
 * Los datos de la tarjeta nunca se guardan (ni en memoria ni en la base de datos).
 */
public class PagoService {

    public void procesar(MetodoPago metodo, String numero, String vencimiento, String cvv, String titular) {
        if (metodo != MetodoPago.TARJETA) {
            return;   // Yape/Plin y efectivo no piden datos de tarjeta
        }
        String digitos = numero == null ? "" : numero.replaceAll("[ -]", "");
        if (!digitos.matches("\\d{13,19}") || !luhn(digitos)) {
            throw new NegocioException("El número de tarjeta no es válido.");
        }
        if (titular == null || titular.trim().length() < 3) {
            throw new NegocioException("Escribe el nombre que aparece en la tarjeta.");
        }
        if (vencimiento == null || !vencimiento.trim().matches("(0[1-9]|1[0-2])/\\d{2}")) {
            throw new NegocioException("El vencimiento debe tener el formato MM/AA.");
        }
        String[] partes = vencimiento.trim().split("/");
        YearMonth vence = YearMonth.of(2000 + Integer.parseInt(partes[1]), Integer.parseInt(partes[0]));
        if (vence.isBefore(YearMonth.now())) {
            throw new NegocioException("La tarjeta está vencida.");
        }
        if (cvv == null || !cvv.trim().matches("\\d{3,4}")) {
            throw new NegocioException("El CVV debe tener 3 o 4 dígitos.");
        }
    }

    /** Algoritmo de Luhn para validar números de tarjeta. */
    static boolean luhn(String digitos) {
        int suma = 0;
        boolean doble = false;
        for (int i = digitos.length() - 1; i >= 0; i--) {
            int d = digitos.charAt(i) - '0';
            if (doble) {
                d *= 2;
                if (d > 9) {
                    d -= 9;
                }
            }
            suma += d;
            doble = !doble;
        }
        return suma % 10 == 0;
    }
}
