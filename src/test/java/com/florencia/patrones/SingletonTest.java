package com.florencia.patrones;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.florencia.config.DatabaseConnection;
import com.florencia.config.Sesion;
import com.florencia.modelo.Rol;
import com.florencia.modelo.Usuario;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class SingletonTest {

    @AfterEach
    void limpiar() {
        Sesion.getInstancia().cerrar();
    }

    @Test
    void siempreDevuelveLaMismaInstancia() {
        assertSame(Sesion.getInstancia(), Sesion.getInstancia());
        assertSame(DatabaseConnection.getInstancia(), DatabaseConnection.getInstancia());
    }

    @Test
    void laSesionGuardaYOlvidaAlUsuario() {
        assertFalse(Sesion.getInstancia().haySesion());
        Usuario u = new Usuario();
        u.setRol(Rol.ADMIN);
        Sesion.getInstancia().setUsuario(u);
        assertTrue(Sesion.getInstancia().haySesion());
        assertTrue(Sesion.getInstancia().esAdmin());
        Sesion.getInstancia().cerrar();
        assertFalse(Sesion.getInstancia().haySesion());
    }
}
