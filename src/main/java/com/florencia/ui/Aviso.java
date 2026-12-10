package com.florencia.ui;

import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JFrame;
import javax.swing.JLayeredPane;
import javax.swing.Timer;

/** Mensaje flotante rosa que aparece abajo en el centro de la ventana y desaparece solo. */
public final class Aviso {

    private static PanelRedondeado actual;

    private Aviso() {
    }

    public static void mostrar(JFrame ventana, String mensaje) {
        JLayeredPane capa = ventana.getLayeredPane();
        if (actual != null) {
            capa.remove(actual);
        }
        PanelRedondeado p = new PanelRedondeado(22, Tema.ROSA, null, new java.awt.GridBagLayout());
        p.add(Ui.etiqueta(mensaje, Tema.sans(Font.BOLD, 13.5f), Tema.BLANCO));
        p.setBorder(javax.swing.BorderFactory.createEmptyBorder(11, 24, 11, 24));
        Dimension d = p.getPreferredSize();
        p.setBounds((capa.getWidth() - d.width) / 2, capa.getHeight() - d.height - 40, d.width, d.height);
        capa.add(p, JLayeredPane.POPUP_LAYER);
        actual = p;
        capa.repaint();
        Timer t = new Timer(2600, e -> {
            capa.remove(p);
            capa.repaint();
            if (actual == p) {
                actual = null;
            }
        });
        t.setRepeats(false);
        t.start();
    }
}
