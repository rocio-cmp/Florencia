package com.florencia.patrones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.florencia.estado.EstadoPedidoFactory;
import com.florencia.estado.EstadoPendiente;
import com.florencia.modelo.Pedido;
import org.junit.jupiter.api.Test;

class EstadoPedidoTest {

    private Pedido nuevo() {
        Pedido p = new Pedido();
        p.setEstado(new EstadoPendiente());
        return p;
    }

    @Test
    void recorreElFlujoNormalHastaEntregado() {
        Pedido p = nuevo();
        p.avanzar();
        assertEquals("PREPARANDO", p.getEstado().getCodigo());
        p.avanzar();
        assertEquals("EN_CAMINO", p.getEstado().getCodigo());
        p.avanzar();
        assertEquals("ENTREGADO", p.getEstado().getCodigo());
        assertTrue(p.getEstado().esFinal());
    }

    @Test
    void unPedidoEntregadoNoAvanzaNiSeCancela() {
        Pedido p = nuevo();
        p.avanzar(); p.avanzar(); p.avanzar();
        assertThrows(IllegalStateException.class, p::avanzar);
        assertThrows(IllegalStateException.class, p::cancelar);
    }

    @Test
    void pendienteSePuedeCancelarYQuedaFinal() {
        Pedido p = nuevo();
        p.cancelar();
        assertEquals("CANCELADO", p.getEstado().getCodigo());
        assertThrows(IllegalStateException.class, p::avanzar);
    }

    @Test
    void laFabricaReconstruyeCadaEstadoDesdeLaBD() {
        for (String codigo : new String[]{"PENDIENTE", "PREPARANDO", "EN_CAMINO", "ENTREGADO", "CANCELADO"}) {
            assertEquals(codigo, EstadoPedidoFactory.desdeCodigo(codigo).getCodigo());
        }
        assertThrows(IllegalArgumentException.class, () -> EstadoPedidoFactory.desdeCodigo("XYZ"));
    }
}
