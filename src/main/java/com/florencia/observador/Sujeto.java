package com.florencia.observador;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Sujeto observable genérico: mantiene la lista de observadores y los notifica. */
public class Sujeto<E> {

    private final List<Observador<E>> observadores = new CopyOnWriteArrayList<>();

    public void agregarObservador(Observador<E> o) {
        if (o != null && !observadores.contains(o)) {
            observadores.add(o);
        }
    }

    public void quitarObservador(Observador<E> o) {
        observadores.remove(o);
    }

    protected void notificar(E evento) {
        for (Observador<E> o : observadores) {
            o.actualizar(evento);
        }
    }
}
