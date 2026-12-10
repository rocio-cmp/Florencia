package com.florencia.estado;

import com.florencia.modelo.Pedido;

/**
 * Patrón STATE (comportamiento): cada estado del pedido decide
 * qué transiciones permite y cuál es el siguiente estado.
 */
public interface EstadoPedidoState {

    /** Código guardado en la BD (PENDIENTE, PREPARANDO, ...). */
    String getCodigo();

    /** Texto que ve el usuario. */
    String getEtiqueta();

    /** Pasa el pedido al siguiente estado del flujo normal. */
    void avanzar(Pedido pedido);

    /** Cancela el pedido si este estado lo permite. */
    void cancelar(Pedido pedido);

    boolean puedeCancelar();

    boolean esFinal();
}
