package com.florencia.ui;

import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Ayudas para armar formularios a mano: etiqueta pequeña arriba y campo debajo. */
final class Formularios {

    private Formularios() {
    }

    static JPanel campo(String etiqueta, JComponent campo) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = Ui.etiqueta(etiqueta, Tema.sans(Font.BOLD, 11.5f), Tema.TEXTO);
        l.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        campo.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        if (campo.getPreferredSize().height < 38) {
            campo.setPreferredSize(new Dimension(campo.getPreferredSize().width, 38));
        }
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, Math.max(38, campo.getPreferredSize().height)));
        p.add(l);
        p.add(Ui.espacioV(5));
        p.add(campo);
        p.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        return p;
    }
}
