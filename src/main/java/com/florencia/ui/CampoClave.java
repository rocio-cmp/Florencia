package com.florencia.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.Icon;
import javax.swing.JPasswordField;

/** Campo de contraseña con el mismo aspecto redondeado que {@link CampoTexto}. */
public class CampoClave extends JPasswordField {

    private final String ayuda;
    private final int arco;

    public CampoClave(String ayuda, int arco) {
        this.ayuda = ayuda;
        this.arco = arco;
        PintorCampo.configurar(this, null);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        PintorCampo.pintarFondo(this, g, arco);
        g.dispose();
        super.paintComponent(g0);
        Graphics2D g2 = (Graphics2D) g0.create();
        PintorCampo.pintarDetalles(this, g2, (Icon) null, ayuda);
        g2.dispose();
    }
}
