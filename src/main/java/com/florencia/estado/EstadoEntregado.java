package com.florencia.estado;

public class EstadoEntregado extends EstadoBase {

    @Override public String getCodigo() { return "ENTREGADO"; }
    @Override public String getEtiqueta() { return "Entregado"; }
    @Override public boolean esFinal() { return true; }
}
