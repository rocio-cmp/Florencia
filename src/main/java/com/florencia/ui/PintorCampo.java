package com.florencia.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;

/** Pinta el fondo redondeado, el ícono y el texto de ayuda de los campos de texto personalizados. */
final class PintorCampo {

    private PintorCampo() {
    }

    static void configurar(JTextComponent c, Icon icono) {
        c.setOpaque(false);
        c.setFont(Tema.sans(java.awt.Font.PLAIN, 13f));
        c.setForeground(Tema.TEXTO);
        c.setCaretColor(Tema.ROSA);
        int izq = 16 + (icono == null ? 0 : icono.getIconWidth() + 8);
        c.setBorder(new EmptyBorder(10, izq, 10, 16));
    }

    static void pintarFondo(JTextComponent c, Graphics2D g, int arco) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D forma = new RoundRectangle2D.Double(0.5, 0.5, c.getWidth() - 1.5, c.getHeight() - 1.5, arco, arco);
        g.setColor(Color.WHITE);
        g.fill(forma);
        g.setColor(c.hasFocus() ? Tema.ROSA : new Color(0xDDD2D5));
        g.draw(forma);
    }

    static void pintarDetalles(JTextComponent c, Graphics2D g, Icon icono, String ayuda) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (icono != null) {
            icono.paintIcon(c, g, 14, (c.getHeight() - icono.getIconHeight()) / 2);
        }
        if (ayuda != null && c.getText().isEmpty()) {
            g.setColor(new Color(0x9A9A9A));
            g.setFont(c.getFont());
            int y = (c.getHeight() - g.getFontMetrics().getHeight()) / 2 + g.getFontMetrics().getAscent();
            g.drawString(ayuda, c.getInsets().left, y);
        }
    }
}
