package com.florencia.estado;

import com.florencia.modelo.Pedido;

public class EstadoPreparando extends EstadoBase {

    @Override public String getCodigo() { return "PREPARANDO"; }
    @Override public String getEtiqueta() { return "Preparando"; }

    @Override
    public void avanzar(Pedido pedido) {
        pedido.setEstado(new EstadoEnCamino());
    }

    @Override
    public void cancelar(Pedido pedido) {
        pedido.setEstado(new EstadoCancelado());
    }

    @Override public boolean puedeCancelar() { return true; }
}
