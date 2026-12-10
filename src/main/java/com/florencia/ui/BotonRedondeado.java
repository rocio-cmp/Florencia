package com.florencia.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;
import javax.swing.JButton;

/** Botón rosa con esquinas redondeadas dibujado a mano (efecto hover y presionado). */
public class BotonRedondeado extends JButton {

    private final int arco;
    private Color fondo;
    private Color fondoHover;
    private Color colorTexto = Color.WHITE;
    private Color borde;
    private boolean encima;
    private int padX = 22;
    private int padY = 11;

    public BotonRedondeado(String texto, Icon icono, int arco) {
        super(texto, icono);
        this.arco = arco;
        this.fondo = Tema.ROSA;
        this.fondoHover = Tema.ROSA_OSCURO;
        setFont(Tema.sans(java.awt.Font.BOLD, 13f));
        setForeground(Color.WHITE);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setIconTextGap(9);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { encima = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { encima = false; repaint(); }
        });
    }

    public BotonRedondeado(String texto, int arco) {
        this(texto, null, arco);
    }

    /** Estilo "fantasma": fondo claro con texto rosa (botones secundarios). */
    public BotonRedondeado secundario() {
        this.fondo = Tema.ROSA_CLARO;
        this.fondoHover = new Color(0xF8D3DB);
        this.colorTexto = Tema.ROSA;
        setForeground(Tema.ROSA);
        return this;
    }

    public BotonRedondeado conColores(Color fondo, Color hover, Color texto) {
        this.fondo = fondo;
        this.fondoHover = hover;
        this.colorTexto = texto;
        setForeground(texto);
        return this;
    }

    public BotonRedondeado conRelleno(int x, int y) {
        this.padX = x;
        this.padY = y;
        return this;
    }

    public BotonRedondeado conBorde(Color c) {
        this.borde = c;
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        if (isPreferredSizeSet()) {
            return super.getPreferredSize();
        }
        FontMetrics fm = getFontMetrics(getFont());
        int ancho = padX * 2;
        int alto = Math.max(fm.getHeight(), getIcon() == null ? 0 : getIcon().getIconHeight()) + padY * 2;
        if (getText() != null && !getText().isEmpty()) {
            ancho += fm.stringWidth(getText());
        }
        if (getIcon() != null) {
            ancho += getIcon().getIconWidth() + (getText() != null && !getText().isEmpty() ? getIconTextGap() : 0);
        }
        return new Dimension(ancho, alto);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Color c = !isEnabled() ? new Color(0xD9C8CC) : (getModel().isPressed() ? fondoHover.darker() : (encima ? fondoHover : fondo));
        g.setColor(c);
        RoundRectangle2D forma = new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, arco, arco);
        g.fill(forma);
        if (borde != null) {
            g.setColor(borde);
            g.draw(forma);
        }
        FontMetrics fm = g.getFontMetrics(getFont());
        g.setFont(getFont());
        int anchoTexto = getText() == null ? 0 : fm.stringWidth(getText());
        int anchoIcono = getIcon() == null ? 0 : getIcon().getIconWidth();
        int gap = anchoTexto > 0 && anchoIcono > 0 ? getIconTextGap() : 0;
        int x = (getWidth() - (anchoTexto + anchoIcono + gap)) / 2;
        if (getIcon() != null) {
            getIcon().paintIcon(this, g, x, (getHeight() - getIcon().getIconHeight()) / 2);
            x += anchoIcono + gap;
        }
        if (anchoTexto > 0) {
            g.setColor(colorTexto);
            g.drawString(getText(), x, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        }
        g.dispose();
    }
}
