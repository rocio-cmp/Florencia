package com.florencia.observador;

import java.util.logging.Logger;

/** Observador: simula el envío de una notificación (correo / WhatsApp) al cliente. */
public class NotificadorObserver implements Observador<EventoPedido> {

    private static final Logger LOG = Logger.getLogger(NotificadorObserver.class.getName());

    @Override
    public void actualizar(EventoPedido evento) {
        LOG.info("Notificación → cliente '" + evento.getPedido().getClienteNombre()
                + "': pedido #" + evento.getPedido().getId()
                + " ahora está " + evento.getPedido().getEstado().getEtiqueta());
    }
}
