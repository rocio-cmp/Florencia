package com.florencia.estado;

import com.florencia.modelo.Pedido;

public class EstadoPendiente extends EstadoBase {

    @Override public String getCodigo() { return "PENDIENTE"; }
    @Override public String getEtiqueta() { return "Pendiente"; }

    @Override
    public void avanzar(Pedido pedido) {
        pedido.setEstado(new EstadoPreparando());
    }

    @Override
    public void cancelar(Pedido pedido) {
        pedido.setEstado(new EstadoCancelado());
    }

    @Override public boolean puedeCancelar() { return true; }
}
