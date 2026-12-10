package com.florencia.ui;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

/** Panel con esquinas redondeadas, borde opcional, degradado opcional y sombra suave. */
public class PanelRedondeado extends JPanel {

    private int arco;
    private Color relleno;
    private Color degradadoA;
    private Color degradadoB;
    private Color borde;
    private boolean sombra;

    public PanelRedondeado(int arco, Color relleno) {
        this(arco, relleno, null, new java.awt.FlowLayout());
    }

    public PanelRedondeado(int arco, Color relleno, Color borde, LayoutManager layout) {
        super(layout);
        this.arco = arco;
        this.relleno = relleno;
        this.borde = borde;
        setOpaque(false);
    }

    public PanelRedondeado conDegradado(Color a, Color b) {
        this.degradadoA = a;
        this.degradadoB = b;
        return this;
    }

    public PanelRedondeado conSombra(boolean s) {
        this.sombra = s;
        return this;
    }

    public void setRelleno(Color c) {
        this.relleno = c;
        repaint();
    }

    public void setBorde(Color c) {
        this.borde = c;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        int margen = sombra ? 3 : 0;
        if (sombra) {
            for (int i = 0; i < 3; i++) {
                g.setColor(new Color(150, 60, 85, 10 + i * 4));
                g.fill(new RoundRectangle2D.Double(i, i + 2, w - 2 * i, h - 2 * i - 1, arco + 2, arco + 2));
            }
        }
        RoundRectangle2D forma = new RoundRectangle2D.Double(0, 0, w - 1 - margen, h - 1 - margen, arco, arco);
        if (degradadoA != null) {
            g.setPaint(new GradientPaint(0, 0, degradadoA, w, h, degradadoB));
        } else if (relleno != null) {
            g.setColor(relleno);
        }
        if (degradadoA != null || relleno != null) {
            g.fill(forma);
        }
        if (borde != null) {
            g.setColor(borde);
            g.draw(forma);
        }
        g.dispose();
        super.paintComponent(g0);
    }
}
