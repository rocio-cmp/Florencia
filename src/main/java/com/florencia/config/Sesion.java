package com.florencia.config;

import com.florencia.modelo.Usuario;

/** Patrón SINGLETON (creacional): guarda el usuario que inició sesión. */
public final class Sesion {

    private static final Sesion INSTANCIA = new Sesion();

    private Usuario usuario;

    private Sesion() {
    }

    public static Sesion getInstancia() {
        return INSTANCIA;
    }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public boolean haySesion() { return usuario != null; }
    public boolean esAdmin() { return usuario != null && usuario.esAdmin(); }
    public void cerrar() { usuario = null; }
}
