package com.florencia.estado;

public class EstadoCancelado extends EstadoBase {

    @Override public String getCodigo() { return "CANCELADO"; }
    @Override public String getEtiqueta() { return "Cancelado"; }
    @Override public boolean esFinal() { return true; }
}
