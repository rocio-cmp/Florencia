package com.florencia.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/**
 * Íconos vectoriales dibujados a mano con Java2D (no se usa ninguna imagen).
 * Cada ícono se dibuja en un cuadrado de lado "s" a partir de (x, y).
 */
public final class Iconos {

    public enum Tipo {
        USUARIO, CORAZON, CARRITO, CAMION, FLOR, ESCUDO, TARJETA, LUPA, PIN, RELOJ, MENU,
        FLECHA, TELEFONO, CORREO, ROSA, INSTAGRAM, FACEBOOK, WHATSAPP, ENVIAR, CERRAR
    }

    private Iconos() {
    }

    /** Crea un {@link Icon} de Swing que dibuja el ícono pedido. */
    public static Icon crear(final Tipo tipo, final int tam, final Color color) {
        return crear(tipo, tam, color, false);
    }

    public static Icon crear(final Tipo tipo, final int tam, final Color color, final boolean relleno) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                dibujar(g2, tipo, x, y, tam, color, relleno);
                g2.dispose();
            }

            @Override public int getIconWidth() { return tam; }
            @Override public int getIconHeight() { return tam; }
        };
    }

    private static BasicStroke trazo(double s) {
        return new BasicStroke((float) Math.max(1.3, s / 13.0), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    }

    /** Dibuja el ícono. Si "relleno" es true, las figuras cerradas se rellenan. */
    public static void dibujar(Graphics2D g, Tipo tipo, double x, double y, double s, Color c, boolean relleno) {
        g.setColor(c);
        g.setStroke(trazo(s));
        switch (tipo) {
            case USUARIO: {
                g.draw(new Ellipse2D.Double(x + s * .3, y + s * .08, s * .4, s * .4));
                g.draw(new Arc2D.Double(x + s * .12, y + s * .55, s * .76, s * .7, 0, 180, Arc2D.OPEN));
                break;
            }
            case CORAZON: {
                Path2D h = corazon(x + s * .06, y + s * .12, s * .88, s * .8);
                if (relleno) {
                    g.fill(h);
                } else {
                    g.draw(h);
                }
                break;
            }
            case CARRITO: {
                Path2D p = new Path2D.Double();
                p.moveTo(x + s * .04, y + s * .1);
                p.lineTo(x + s * .2, y + s * .1);
                p.lineTo(x + s * .32, y + s * .62);
                p.lineTo(x + s * .84, y + s * .62);
                p.lineTo(x + s * .94, y + s * .24);
                p.lineTo(x + s * .24, y + s * .24);
                g.draw(p);
                g.fill(new Ellipse2D.Double(x + s * .3, y + s * .78, s * .15, s * .15));
                g.fill(new Ellipse2D.Double(x + s * .7, y + s * .78, s * .15, s * .15));
                break;
            }
            case CAMION: {
                g.draw(new RoundRectangle2D.Double(x + s * .04, y + s * .22, s * .56, s * .46, 3, 3));
                Path2D cab = new Path2D.Double();
                cab.moveTo(x + s * .6, y + s * .34);
                cab.lineTo(x + s * .8, y + s * .34);
                cab.lineTo(x + s * .96, y + s * .52);
                cab.lineTo(x + s * .96, y + s * .68);
                cab.lineTo(x + s * .6, y + s * .68);
                g.draw(cab);
                g.setColor(Tema.BLANCO);
                g.fill(new Ellipse2D.Double(x + s * .16, y + s * .62, s * .2, s * .2));
                g.fill(new Ellipse2D.Double(x + s * .66, y + s * .62, s * .2, s * .2));
                g.setColor(c);
                g.draw(new Ellipse2D.Double(x + s * .16, y + s * .62, s * .2, s * .2));
                g.draw(new Ellipse2D.Double(x + s * .66, y + s * .62, s * .2, s * .2));
                break;
            }
            case FLOR: {
                double cx = x + s * .5, cy = y + s * .32, r = s * .17;
                for (int i = 0; i < 5; i++) {
                    double a = Math.toRadians(-90 + i * 72);
                    g.draw(new Ellipse2D.Double(cx + Math.cos(a) * r * 1.15 - r * .8, cy + Math.sin(a) * r * 1.15 - r * .8,
                            r * 1.6, r * 1.6));
                }
                g.draw(new Line2D.Double(cx, cy + r * 1.9, cx, y + s * .95));
                Path2D hoja = new Path2D.Double();
                hoja.moveTo(cx, y + s * .8);
                hoja.quadTo(cx + s * .3, y + s * .7, cx + s * .32, y + s * .54);
                hoja.quadTo(cx + s * .05, y + s * .55, cx, y + s * .8);
                g.draw(hoja);
                break;
            }
            case ESCUDO: {
                Path2D e = new Path2D.Double();
                e.moveTo(x + s * .5, y + s * .04);
                e.lineTo(x + s * .9, y + s * .2);
                e.curveTo(x + s * .9, y + s * .6, x + s * .75, y + s * .84, x + s * .5, y + s * .96);
                e.curveTo(x + s * .25, y + s * .84, x + s * .1, y + s * .6, x + s * .1, y + s * .2);
                e.closePath();
                g.draw(e);
                g.draw(new Line2D.Double(x + s * .32, y + s * .5, x + s * .46, y + s * .64));
                g.draw(new Line2D.Double(x + s * .46, y + s * .64, x + s * .7, y + s * .36));
                break;
            }
            case TARJETA: {
                g.draw(new RoundRectangle2D.Double(x + s * .04, y + s * .2, s * .92, s * .62, 7, 7));
                g.fill(new RoundRectangle2D.Double(x + s * .04, y + s * .36, s * .92, s * .1, 0, 0));
                g.draw(new Line2D.Double(x + s * .16, y + s * .66, x + s * .36, y + s * .66));
                break;
            }
            case LUPA: {
                g.draw(new Ellipse2D.Double(x + s * .1, y + s * .1, s * .58, s * .58));
                g.draw(new Line2D.Double(x + s * .6, y + s * .6, x + s * .9, y + s * .9));
                break;
            }
            case PIN: {
                Path2D p = new Path2D.Double();
                p.moveTo(x + s * .5, y + s * .95);
                p.curveTo(x + s * .15, y + s * .55, x + s * .15, y + s * .5, x + s * .15, y + s * .38);
                p.curveTo(x + s * .15, y + s * .15, x + s * .85, y + s * .15, x + s * .85, y + s * .38);
                p.curveTo(x + s * .85, y + s * .5, x + s * .85, y + s * .55, x + s * .5, y + s * .95);
                g.draw(p);
                g.draw(new Ellipse2D.Double(x + s * .4, y + s * .28, s * .2, s * .2));
                break;
            }
            case RELOJ: {
                g.draw(new Ellipse2D.Double(x + s * .08, y + s * .08, s * .84, s * .84));
                g.draw(new Line2D.Double(x + s * .5, y + s * .26, x + s * .5, y + s * .5));
                g.draw(new Line2D.Double(x + s * .5, y + s * .5, x + s * .68, y + s * .6));
                break;
            }
            case MENU: {
                for (int i = 0; i < 3; i++) {
                    g.draw(new Line2D.Double(x + s * .12, y + s * (.25 + i * .25), x + s * .88, y + s * (.25 + i * .25)));
                }
                break;
            }
            case FLECHA: {
                g.draw(new Line2D.Double(x + s * .1, y + s * .5, x + s * .88, y + s * .5));
                g.draw(new Line2D.Double(x + s * .6, y + s * .22, x + s * .88, y + s * .5));
                g.draw(new Line2D.Double(x + s * .6, y + s * .78, x + s * .88, y + s * .5));
                break;
            }
            case TELEFONO: {
                Path2D p = new Path2D.Double();
                p.moveTo(x + s * .18, y + s * .1);
                p.lineTo(x + s * .36, y + s * .1);
                p.lineTo(x + s * .44, y + s * .34);
                p.lineTo(x + s * .32, y + s * .44);
                p.curveTo(x + s * .42, y + s * .62, x + s * .52, y + s * .7, x + s * .66, y + s * .76);
                p.lineTo(x + s * .76, y + s * .64);
                p.lineTo(x + s * .9, y + s * .72);
                p.lineTo(x + s * .9, y + s * .86);
                p.curveTo(x + s * .5, y + s * .96, x + s * .06, y + s * .5, x + s * .18, y + s * .1);
                g.draw(p);
                break;
            }
            case CORREO: {
                g.draw(new RoundRectangle2D.Double(x + s * .06, y + s * .2, s * .88, s * .62, 5, 5));
                Path2D v = new Path2D.Double();
                v.moveTo(x + s * .08, y + s * .26);
                v.lineTo(x + s * .5, y + s * .56);
                v.lineTo(x + s * .92, y + s * .26);
                g.draw(v);
                break;
            }
            case ROSA: {
                rosaLogo(g, x, y, s, c);
                break;
            }
            case INSTAGRAM: {
                g.draw(new RoundRectangle2D.Double(x + s * .1, y + s * .1, s * .8, s * .8, s * .3, s * .3));
                g.draw(new Ellipse2D.Double(x + s * .3, y + s * .3, s * .4, s * .4));
                g.fill(new Ellipse2D.Double(x + s * .68, y + s * .2, s * .08, s * .08));
                break;
            }
            case FACEBOOK: {
                g.draw(new Ellipse2D.Double(x + s * .06, y + s * .06, s * .88, s * .88));
                letra(g, "f", x, y, s, c);
                break;
            }
            case WHATSAPP: {
                g.draw(new Ellipse2D.Double(x + s * .08, y + s * .06, s * .84, s * .84));
                Path2D cola = new Path2D.Double();
                cola.moveTo(x + s * .2, y + s * .72);
                cola.lineTo(x + s * .1, y + s * .96);
                cola.lineTo(x + s * .36, y + s * .86);
                g.draw(cola);
                g.draw(new Arc2D.Double(x + s * .32, y + s * .3, s * .36, s * .36, 120, 180, Arc2D.OPEN));
                break;
            }
            case ENVIAR: {
                Path2D p = new Path2D.Double();
                p.moveTo(x + s * .08, y + s * .46);
                p.lineTo(x + s * .92, y + s * .1);
                p.lineTo(x + s * .66, y + s * .88);
                p.lineTo(x + s * .46, y + s * .58);
                p.closePath();
                g.draw(p);
                g.draw(new Line2D.Double(x + s * .46, y + s * .58, x + s * .92, y + s * .1));
                break;
            }
            case CERRAR: {
                g.draw(new Line2D.Double(x + s * .2, y + s * .2, x + s * .8, y + s * .8));
                g.draw(new Line2D.Double(x + s * .8, y + s * .2, x + s * .2, y + s * .8));
                break;
            }
            default:
                break;
        }
    }

    private static void letra(Graphics2D g, String t, double x, double y, double s, Color c) {
        g.setColor(c);
        Font f = Tema.sans(Font.BOLD, (float) (s * .62));
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(t, (float) (x + s / 2 - fm.stringWidth(t) / 2.0), (float) (y + s / 2 + fm.getAscent() * .36));
    }

    /** Silueta de corazón con dos curvas. */
    public static Path2D corazon(double x, double y, double w, double h) {
        Path2D p = new Path2D.Double();
        p.moveTo(x + w * .5, y + h);
        p.curveTo(x - w * .1, y + h * .55, x + w * .02, y - h * .05, x + w * .27, y);
        p.curveTo(x + w * .42, y + h * .02, x + w * .5, y + h * .12, x + w * .5, y + h * .22);
        p.curveTo(x + w * .5, y + h * .12, x + w * .58, y + h * .02, x + w * .73, y);
        p.curveTo(x + w * .98, y - h * .05, x + w * 1.1, y + h * .55, x + w * .5, y + h);
        p.closePath();
        return p;
    }

    /** Logo: una rosa de contorno hecha con arcos y pétalos. */
    private static void rosaLogo(Graphics2D g, double x, double y, double s, Color c) {
        g.setStroke(new BasicStroke((float) Math.max(1.4, s / 20.0), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        double cx = x + s * .5, cy = y + s * .44;
        // pétalos externos
        for (int i = 0; i < 6; i++) {
            double a = Math.toRadians(i * 60 - 90);
            double px = cx + Math.cos(a) * s * .26, py = cy + Math.sin(a) * s * .24;
            g.draw(new Ellipse2D.Double(px - s * .2, py - s * .2, s * .4, s * .4));
        }
        // centro en espiral
        for (int k = 1; k <= 3; k++) {
            double r = s * .07 * k;
            g.draw(new Arc2D.Double(cx - r, cy - r, r * 2, r * 2, 30 + k * 60, 250, Arc2D.OPEN));
        }
        // hojas
        Path2D h1 = new Path2D.Double();
        h1.moveTo(cx - s * .05, y + s * .93);
        h1.quadTo(cx - s * .38, y + s * .9, cx - s * .42, y + s * .68);
        h1.quadTo(cx - s * .1, y + s * .7, cx - s * .05, y + s * .93);
        g.draw(h1);
        Path2D h2 = new Path2D.Double();
        h2.moveTo(cx + s * .05, y + s * .93);
        h2.quadTo(cx + s * .38, y + s * .9, cx + s * .42, y + s * .68);
        h2.quadTo(cx + s * .1, y + s * .7, cx + s * .05, y + s * .93);
        g.draw(h2);
    }
}
