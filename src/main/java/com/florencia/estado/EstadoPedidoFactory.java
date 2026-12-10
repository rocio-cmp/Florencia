package com.florencia.estado;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Reconstruye el objeto estado a partir del código guardado en la BD. */
public final class EstadoPedidoFactory {

    private static final Map<String, Supplier<EstadoPedidoState>> ESTADOS = new HashMap<>();
    static {
        ESTADOS.put("PENDIENTE", EstadoPendiente::new);
        ESTADOS.put("PREPARANDO", EstadoPreparando::new);
        ESTADOS.put("EN_CAMINO", EstadoEnCamino::new);
        ESTADOS.put("ENTREGADO", EstadoEntregado::new);
        ESTADOS.put("CANCELADO", EstadoCancelado::new);
    }

    private EstadoPedidoFactory() {
    }

    public static EstadoPedidoState desdeCodigo(String codigo) {
        Supplier<EstadoPedidoState> creador = codigo == null ? null : ESTADOS.get(codigo);
        if (creador == null) {
            throw new IllegalArgumentException("Estado desconocido: " + codigo);
        }
        return creador.get();
    }
}
