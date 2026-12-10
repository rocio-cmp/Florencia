package com.florencia.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.Icon;
import javax.swing.JTextField;

/** Campo de texto con borde redondeado, ícono inicial y texto de ayuda (placeholder). */
public class CampoTexto extends JTextField {

    private final Icon icono;
    private final String ayuda;
    private final int arco;

    public CampoTexto(String ayuda, Icon icono, int arco) {
        this.ayuda = ayuda;
        this.icono = icono;
        this.arco = arco;
        PintorCampo.configurar(this, icono);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        PintorCampo.pintarFondo(this, g, arco);
        g.dispose();
        super.paintComponent(g0);
        Graphics2D g2 = (Graphics2D) g0.create();
        PintorCampo.pintarDetalles(this, g2, icono, ayuda);
        g2.dispose();
    }
}
