package com.florencia.observador;

/** Patrón OBSERVER (comportamiento): quien quiera enterarse de un evento implementa esta interfaz. */
public interface Observador<E> {

    void actualizar(E evento);
}
