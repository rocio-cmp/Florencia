package com.florencia.servicio;

import com.florencia.repositorio.SuscriptorRepository;
import com.florencia.util.Formato;
import com.florencia.util.NegocioException;

/** Responsabilidad única: suscripción al boletín. */
public class SuscripcionService {

    private final SuscriptorRepository suscriptores;

    public SuscripcionService(SuscriptorRepository suscriptores) {
        this.suscriptores = suscriptores;
    }

    /** @return true si es una suscripción nueva, false si el correo ya estaba registrado. */
    public boolean suscribir(String email) {
        if (!Formato.emailValido(email)) {
            throw new NegocioException("Escribe un correo válido para suscribirte.");
        }
        return suscriptores.registrar(email.trim().toLowerCase());
    }
}
