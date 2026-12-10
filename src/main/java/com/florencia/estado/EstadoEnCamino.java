package com.florencia.estado;

import com.florencia.modelo.Pedido;

public class EstadoEnCamino extends EstadoBase {

    @Override public String getCodigo() { return "EN_CAMINO"; }
    @Override public String getEtiqueta() { return "En camino"; }

    @Override
    public void avanzar(Pedido pedido) {
        pedido.setEstado(new EstadoEntregado());
    }

    // cancelar() hereda el comportamiento por defecto: ya salió del taller.
}
