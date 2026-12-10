package com.florencia.ui;

import com.florencia.modelo.Paleta;
import com.florencia.modelo.TipoProducto;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Random;

/**
 * Ilustraciones florales dibujadas por código (Java2D): ramos, tulipanes, cajas, novia, regalos.
 * Reemplazan a las fotos del diseño. Si el producto tiene una imagen real en /img, se usa esa.
 */
public final class ArteFloral {

    private static final Color VERDE_A = new Color(0x8DAE80);
    private static final Color VERDE_B = new Color(0x5F8A5A);
    private static final Color VERDE_C = new Color(0xA9C69A);

    private ArteFloral() {
    }

    // ---------------------------------------------------------------- utilidades
    private static Color mezcla(Color a, Color b, double t) {
        return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    private static Color[] colores(Paleta p) {
        int[] v = p.getFlores();
        Color[] c = new Color[v.length];
        for (int i = 0; i < v.length; i++) {
            c[i] = new Color(v[i]);
        }
        return c;
    }

    public static Color fondo(Paleta p) {
        return new Color(p.getFondo());
    }

    // ---------------------------------------------------------------- punto de entrada
    /** Dibuja la ilustración dentro del rectángulo (x, y, w, h). */
    public static void pintar(Graphics2D g0, int x, int y, int w, int h, Paleta paleta, TipoProducto tipo, long semilla) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate(x, y);
        Random r = new Random(semilla * 7919L + 13);
        switch (tipo) {
            case MONORAMO:
                tulipanes(g, w, h, paleta, r);
                break;
            case CAJA:
                caja(g, w, h, paleta, r, false);
                break;
            case COMPOSICION:
                caja(g, w, h, paleta, r, true);
                break;
            case BODA:
                novia(g, w, h, r);
                break;
            case REGALO:
                regalo(g, w, h);
                break;
            case RAMO:
            default:
                ramo(g, w, h, paleta, r);
        }
        g.dispose();
    }

    // ---------------------------------------------------------------- primitivas
    private static Ellipse2D circulo(double cx, double cy, double r) {
        return new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r);
    }

    /** Pétalo ovalado rotado alrededor de su propio centro. */
    private static void petalo(Graphics2D g, double px, double py, double ancho, double alto, double ang,
                               Color relleno, Color borde) {
        AffineTransform viejo = g.getTransform();
        g.rotate(ang, px, py);
        Ellipse2D e = new Ellipse2D.Double(px - ancho / 2, py - alto / 2, ancho, alto);
        g.setPaint(new GradientPaint((float) px, (float) (py - alto / 2), mezcla(relleno, Color.WHITE, .3),
                (float) px, (float) (py + alto / 2), relleno));
        g.fill(e);
        g.setColor(borde);
        g.setStroke(new BasicStroke(0.8f));
        g.draw(e);
        g.setTransform(viejo);
    }

    /** Rosa vista de frente: base, dos anillos de pétalos y espiral central. */
    private static void rosa(Graphics2D g, double cx, double cy, double r, Color c, Random rnd) {
        Color oscuro = mezcla(c, new Color(0x7A1F3D), .28);
        Color claro = mezcla(c, Color.WHITE, .38);
        g.setColor(new Color(0, 0, 0, 30));
        g.fill(circulo(cx + r * .08, cy + r * .12, r));
        g.setPaint(new RadialGradientPaint(new Point2D.Double(cx - r * .25, cy - r * .3), (float) (r * 1.3),
                new float[]{0f, 1f}, new Color[]{claro, c}));
        g.fill(circulo(cx, cy, r));
        double giro = rnd.nextDouble() * Math.PI;
        for (int i = 0; i < 7; i++) {
            double a = giro + i * 2 * Math.PI / 7;
            petalo(g, cx + Math.cos(a) * r * .6, cy + Math.sin(a) * r * .6, r * .78, r * .62, a, c, oscuro);
        }
        for (int i = 0; i < 5; i++) {
            double a = giro + 0.4 + i * 2 * Math.PI / 5;
            petalo(g, cx + Math.cos(a) * r * .32, cy + Math.sin(a) * r * .32, r * .56, r * .46, a, claro, oscuro);
        }
        g.setStroke(new BasicStroke((float) Math.max(1f, r * .05), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(oscuro);
        for (int k = 1; k <= 3; k++) {
            double rr = r * .1 * k;
            g.draw(new Arc2D.Double(cx - rr, cy - rr, rr * 2, rr * 2, 20 + k * 80, 250, Arc2D.OPEN));
        }
    }

    /** Peonía: más capas de pétalos grandes y suaves. */
    private static void peonia(Graphics2D g, double cx, double cy, double r, Color c, Random rnd) {
        Color oscuro = mezcla(c, new Color(0x8A2A4A), .22);
        Color claro = mezcla(c, Color.WHITE, .5);
        g.setColor(new Color(0, 0, 0, 28));
        g.fill(circulo(cx + r * .08, cy + r * .12, r));
        g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), (float) r,
                new float[]{0f, 1f}, new Color[]{claro, c}));
        g.fill(circulo(cx, cy, r));
        int[] cuenta = {9, 8, 6, 5};
        double[] dist = {.72, .52, .32, .12};
        double[] tam = {.62, .58, .5, .4};
        for (int capa = 0; capa < 4; capa++) {
            double giro = rnd.nextDouble() * Math.PI;
            Color relleno = mezcla(c, claro, capa / 3.0);
            for (int i = 0; i < cuenta[capa]; i++) {
                double a = giro + i * 2 * Math.PI / cuenta[capa];
                petalo(g, cx + Math.cos(a) * r * dist[capa], cy + Math.sin(a) * r * dist[capa],
                        r * tam[capa] * 1.2, r * tam[capa], a, relleno, oscuro);
            }
        }
        g.setColor(new Color(0xF6D27A));
        for (int i = 0; i < 6; i++) {
            g.fill(circulo(cx + (rnd.nextDouble() - .5) * r * .2, cy + (rnd.nextDouble() - .5) * r * .2, r * .03));
        }
    }

    private static Path2D formaPetalo(double largo, double ancho) {
        Path2D p = new Path2D.Double();
        p.moveTo(0, 0);
        p.curveTo(-ancho * .9, -largo * .1, -ancho * .95, -largo * .8, 0, -largo);
        p.curveTo(ancho * .95, -largo * .8, ancho * .9, -largo * .1, 0, 0);
        p.closePath();
        return p;
    }

    /** Tulipán: tres pétalos puntiagudos. (cx, cy) es la base de la flor. */
    private static void tulipan(Graphics2D g, double cx, double cy, double s, Color c, double giro) {
        Color oscuro = mezcla(c, new Color(0x8A2A4A), .3);
        Color claro = mezcla(c, Color.WHITE, .35);
        double[] angulos = {-24, 24, 0};
        for (int i = 0; i < 3; i++) {
            AffineTransform viejo = g.getTransform();
            g.translate(cx, cy);
            g.rotate(giro + Math.toRadians(angulos[i]));
            Path2D f = formaPetalo(s * 1.25, s * .5);
            Color base = i == 2 ? claro : c;
            g.setPaint(new GradientPaint(0, (float) (-s * 1.2), mezcla(base, Color.WHITE, .25), 0, 0, base));
            g.fill(f);
            g.setColor(oscuro);
            g.setStroke(new BasicStroke(0.9f));
            g.draw(f);
            g.setTransform(viejo);
        }
    }

    private static void hoja(Graphics2D g, double x, double y, double largo, double ancho, double ang, Color c) {
        AffineTransform viejo = g.getTransform();
        g.translate(x, y);
        g.rotate(ang);
        Path2D p = new Path2D.Double();
        p.moveTo(0, 0);
        p.curveTo(largo * .3, -ancho, largo * .75, -ancho * .8, largo, 0);
        p.curveTo(largo * .75, ancho * .8, largo * .3, ancho, 0, 0);
        p.closePath();
        g.setPaint(new GradientPaint(0, (float) -ancho, mezcla(c, Color.WHITE, .25), 0, (float) ancho, mezcla(c, Color.BLACK, .12)));
        g.fill(p);
        g.setColor(mezcla(c, Color.BLACK, .25));
        g.setStroke(new BasicStroke(0.9f));
        g.draw(new Line2D.Double(0, 0, largo * .92, 0));
        g.setTransform(viejo);
    }

    private static void relleno(Graphics2D g, double cx, double cy, double rx, double ry, int n, Random rnd) {
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2;
            double d = .55 + rnd.nextDouble() * .5;
            double px = cx + Math.cos(a) * rx * d, py = cy + Math.sin(a) * ry * d;
            g.setColor(new Color(255, 255, 255, 235));
            g.fill(circulo(px, py, 2.4 + rnd.nextDouble() * 1.6));
        }
    }

    private static void lazo(Graphics2D g, double cx, double cy, double s, Color c) {
        Color oscuro = mezcla(c, Color.BLACK, .18);
        Path2D colaIzq = new Path2D.Double();
        colaIzq.moveTo(cx, cy);
        colaIzq.curveTo(cx - s * .3, cy + s * .5, cx - s * .5, cy + s * .8, cx - s * .6, cy + s * 1.2);
        colaIzq.lineTo(cx - s * .35, cy + s * 1.05);
        colaIzq.curveTo(cx - s * .3, cy + s * .8, cx - s * .1, cy + s * .5, cx, cy);
        Path2D colaDer = new Path2D.Double();
        colaDer.moveTo(cx, cy);
        colaDer.curveTo(cx + s * .3, cy + s * .5, cx + s * .5, cy + s * .8, cx + s * .6, cy + s * 1.2);
        colaDer.lineTo(cx + s * .35, cy + s * 1.05);
        colaDer.curveTo(cx + s * .3, cy + s * .8, cx + s * .1, cy + s * .5, cx, cy);
        g.setColor(oscuro);
        g.fill(colaIzq);
        g.fill(colaDer);
        for (int lado = -1; lado <= 1; lado += 2) {
            Path2D lobulo = new Path2D.Double();
            lobulo.moveTo(cx, cy);
            lobulo.curveTo(cx + lado * s * .5, cy - s * .7, cx + lado * s * 1.05, cy - s * .45, cx + lado * s * 1.0, cy + s * .05);
            lobulo.curveTo(cx + lado * s * .95, cy + s * .5, cx + lado * s * .4, cy + s * .35, cx, cy);
            g.setPaint(new GradientPaint((float) cx, (float) (cy - s * .5), mezcla(c, Color.WHITE, .25), (float) cx, (float) (cy + s * .4), c));
            g.fill(lobulo);
            g.setColor(oscuro);
            g.setStroke(new BasicStroke(1f));
            g.draw(lobulo);
        }
        g.setColor(c);
        g.fill(circulo(cx, cy, s * .2));
        g.setColor(oscuro);
        g.draw(circulo(cx, cy, s * .2));
    }

    // ---------------------------------------------------------------- RAMO
    private static void papelRamo(Graphics2D g, int w, int h, Paleta p) {
        Color papel = new Color(p.getPapel());
        Color oscuro = mezcla(papel, new Color(0x9A4A60), .22);
        // hoja trasera
        Path2D atras = new Path2D.Double();
        atras.moveTo(w * .08, h * .50);
        atras.curveTo(w * .2, h * .62, w * .4, h * .8, w * .46, h * .98);
        atras.lineTo(w * .54, h * .98);
        atras.curveTo(w * .62, h * .8, w * .8, h * .62, w * .92, h * .50);
        atras.closePath();
        g.setPaint(new GradientPaint(0, (float) (h * .5), mezcla(papel, Color.WHITE, .25), 0, h, mezcla(papel, oscuro, .5)));
        g.fill(atras);
        // hoja delantera izquierda
        Path2D izq = new Path2D.Double();
        izq.moveTo(w * .14, h * .52);
        izq.curveTo(w * .28, h * .5, w * .45, h * .56, w * .56, h * .6);
        izq.curveTo(w * .54, h * .78, w * .5, h * .9, w * .47, h * .98);
        izq.curveTo(w * .3, h * .84, w * .2, h * .68, w * .14, h * .52);
        izq.closePath();
        g.setPaint(new GradientPaint((float) (w * .14), 0, mezcla(papel, Color.WHITE, .45), (float) (w * .55), 0, papel));
        g.fill(izq);
        g.setColor(oscuro);
        g.setStroke(new BasicStroke(0.9f));
        g.draw(izq);
        // hoja delantera derecha
        Path2D der = new Path2D.Double();
        der.moveTo(w * .86, h * .52);
        der.curveTo(w * .72, h * .5, w * .55, h * .56, w * .44, h * .6);
        der.curveTo(w * .46, h * .78, w * .5, h * .9, w * .53, h * .98);
        der.curveTo(w * .7, h * .84, w * .8, h * .68, w * .86, h * .52);
        der.closePath();
        g.setPaint(new GradientPaint((float) (w * .86), 0, mezcla(papel, Color.WHITE, .2), (float) (w * .44), 0, mezcla(papel, oscuro, .35)));
        g.fill(der);
        g.setColor(oscuro);
        g.draw(der);
    }

    private static void ramo(Graphics2D g, int w, int h, Paleta p, Random r) {
        Color[] col = colores(p);
        double cx = w * .5, cy = h * .36, rx = w * .34, ry = h * .26;
        boolean peonia = p == Paleta.PEONIA;

        // follaje detrás
        for (int i = 0; i < 11; i++) {
            double a = Math.PI + i * Math.PI / 10.0;
            double px = cx + Math.cos(a) * rx * 1.0, py = cy + Math.sin(a) * ry * 1.05 + h * .04;
            Color verde = i % 3 == 0 ? VERDE_C : (i % 2 == 0 ? VERDE_A : VERDE_B);
            hoja(g, px, py, w * .2, w * .06, a + (r.nextDouble() - .5) * .4, verde);
        }
        hoja(g, cx - rx * .9, cy + ry * .5, w * .18, w * .055, Math.toRadians(190), VERDE_A);
        hoja(g, cx + rx * .9, cy + ry * .5, w * .18, w * .055, Math.toRadians(-10), VERDE_A);

        // flores: de afuera hacia adentro
        int[] cuenta = {11, 6, 1};
        double[] dist = {.92, .52, 0};
        double[] radio = {.105, .12, .14};
        for (int anillo = 0; anillo < 3; anillo++) {
            double giro = r.nextDouble() * 1.5;
            for (int i = 0; i < cuenta[anillo]; i++) {
                double a = giro + i * 2 * Math.PI / cuenta[anillo];
                double fx = cx + Math.cos(a) * rx * dist[anillo];
                double fy = cy + Math.sin(a) * ry * dist[anillo] * 1.05;
                double rad = w * radio[anillo] * (0.9 + r.nextDouble() * .25);
                Color c = col[r.nextInt(col.length)];
                if (peonia && anillo > 0) {
                    peonia(g, fx, fy, rad * 1.15, c, r);
                } else {
                    rosa(g, fx, fy, rad, c, r);
                }
            }
        }
        relleno(g, cx, cy, rx * 1.05, ry * 1.05, 26, r);
        papelRamo(g, w, h, p);
        lazo(g, cx, h * .66, w * .11, new Color(p.getCinta()));
    }

    // ---------------------------------------------------------------- MONORAMO (tulipanes)
    private static void tulipanes(Graphics2D g, int w, int h, Paleta p, Random r) {
        Color[] col = colores(p);
        double base = h * .94;
        int n = 7;
        double[] hx = new double[n], hy = new double[n];
        for (int i = 0; i < n; i++) {
            hx[i] = w * (.2 + .6 * i / (n - 1.0));
            hy[i] = h * (.32 + .1 * Math.abs(i - 3) / 3.0 + r.nextDouble() * .05);
        }
        // hojas largas atrás
        hoja(g, w * .5, base, h * .62, w * .06, Math.toRadians(-125), VERDE_A);
        hoja(g, w * .5, base, h * .62, w * .06, Math.toRadians(-55), VERDE_B);
        // tallos
        g.setStroke(new BasicStroke((float) (w * .018), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < n; i++) {
            g.setColor(i % 2 == 0 ? VERDE_B : VERDE_A);
            Path2D t = new Path2D.Double();
            t.moveTo(w * .5, base);
            t.quadTo((w * .5 + hx[i]) / 2, (base + hy[i]) / 2 + h * .06, hx[i], hy[i]);
            g.draw(t);
        }
        // papel / cinta
        double nudo = h * .72;
        Path2D papel = new Path2D.Double();
        papel.moveTo(w * .3, h * .58);
        papel.lineTo(w * .7, h * .58);
        papel.lineTo(w * .56, h * .98);
        papel.lineTo(w * .44, h * .98);
        papel.closePath();
        g.setColor(new Color(p.getPapel()));
        g.fill(papel);
        g.setColor(mezcla(new Color(p.getPapel()), Color.BLACK, .12));
        g.setStroke(new BasicStroke(1f));
        g.draw(papel);
        lazo(g, w * .5, nudo, w * .1, new Color(p.getCinta()));
        // flores
        for (int i = 0; i < n; i++) {
            double giro = Math.toRadians((hx[i] - w * .5) / w * 30);
            tulipan(g, hx[i], hy[i], w * .11, col[i % col.length], giro);
        }
    }

    // ---------------------------------------------------------------- CAJA / COMPOSICIÓN
    private static void caja(Graphics2D g, int w, int h, Paleta p, Random r, boolean alta) {
        Color[] col = colores(p);
        Color cajaColor = alta ? new Color(0xF4ECE6) : new Color(p.getPapel());
        Color oscuro = mezcla(cajaColor, new Color(0x8A4A5A), .3);
        double cx = w * .5;
        double cuerpoY = h * (alta ? .6 : .66), cuerpoH = h * (alta ? .34 : .28);
        double cuerpoX = w * .2, cuerpoW = w * .6;

        // follaje
        for (int i = 0; i < 9; i++) {
            double a = Math.PI + i * Math.PI / 8.0;
            hoja(g, cx + Math.cos(a) * w * .26, h * .5 + Math.sin(a) * h * .1,
                    w * .17, w * .05, a, i % 2 == 0 ? VERDE_A : VERDE_B);
        }
        // flores en cúpula
        int[] cuenta = {9, 5, 1};
        double[] dist = {.95, .5, 0};
        double rx = w * .29, ry = h * .17, cy = h * .46;
        for (int anillo = 0; anillo < 3; anillo++) {
            double giro = r.nextDouble();
            for (int i = 0; i < cuenta[anillo]; i++) {
                double a = giro + i * 2 * Math.PI / cuenta[anillo];
                double fx = cx + Math.cos(a) * rx * dist[anillo];
                double fy = cy + Math.sin(a) * ry * dist[anillo] * 0.9;
                double rad = w * (anillo == 2 ? .13 : .1) * (0.9 + r.nextDouble() * .2);
                Color c = col[r.nextInt(col.length)];
                if (p == Paleta.PEONIA) {
                    peonia(g, fx, fy, rad * 1.1, c, r);
                } else {
                    rosa(g, fx, fy, rad, c, r);
                }
            }
        }
        relleno(g, cx, cy, rx, ry, 14, r);

        // cuerpo de la caja
        g.setColor(new Color(0, 0, 0, 30));
        g.fill(new Ellipse2D.Double(cuerpoX, cuerpoY + cuerpoH - h * .02, cuerpoW, h * .05));
        RoundRectangle2D cuerpo = new RoundRectangle2D.Double(cuerpoX, cuerpoY, cuerpoW, cuerpoH, 14, 14);
        g.setPaint(new GradientPaint((float) cuerpoX, 0, mezcla(cajaColor, Color.WHITE, .35), (float) (cuerpoX + cuerpoW), 0,
                mezcla(cajaColor, oscuro, .45)));
        g.fill(cuerpo);
        g.setColor(oscuro);
        g.setStroke(new BasicStroke(1f));
        g.draw(cuerpo);
        // tapa
        RoundRectangle2D tapa = new RoundRectangle2D.Double(cuerpoX - w * .02, cuerpoY - h * .035, cuerpoW + w * .04, h * .07, 12, 12);
        g.setPaint(new GradientPaint((float) cuerpoX, 0, mezcla(cajaColor, Color.WHITE, .5), (float) (cuerpoX + cuerpoW), 0,
                mezcla(cajaColor, oscuro, .3)));
        g.fill(tapa);
        g.setColor(oscuro);
        g.draw(tapa);
        // cinta
        double cintaY = cuerpoY + cuerpoH * .52;
        g.setColor(new Color(p.getCinta()));
        g.fill(new RoundRectangle2D.Double(cuerpoX, cintaY, cuerpoW, cuerpoH * .09, 3, 3));
        lazo(g, cx, cintaY + cuerpoH * .045, w * .075, new Color(p.getCinta()));
    }

    // ---------------------------------------------------------------- BODA
    private static void novia(Graphics2D g, int w, int h, Random r) {
        Color piel = new Color(0xF0CDB8);
        // vestido
        Path2D vestido = new Path2D.Double();
        vestido.moveTo(w * .26, h * .22);
        vestido.curveTo(w * .36, h * .12, w * .64, h * .12, w * .74, h * .22);
        vestido.lineTo(w * .8, h * .98);
        vestido.lineTo(w * .2, h * .98);
        vestido.closePath();
        g.setPaint(new GradientPaint(0, (float) (h * .2), Color.WHITE, 0, h, new Color(0xE9E6E4)));
        g.fill(vestido);
        g.setColor(new Color(0xD9D4D2));
        g.setStroke(new BasicStroke(1f));
        g.draw(vestido);
        // escote y cuello
        Path2D escote = new Path2D.Double();
        escote.moveTo(w * .4, h * .15);
        escote.curveTo(w * .44, h * .32, w * .56, h * .32, w * .6, h * .15);
        escote.curveTo(w * .56, h * .12, w * .44, h * .12, w * .4, h * .15);
        g.setColor(piel);
        g.fill(escote);
        g.fill(new Ellipse2D.Double(w * .26, h * .15, w * .12, h * .12));
        g.fill(new Ellipse2D.Double(w * .62, h * .15, w * .12, h * .12));
        // encaje
        g.setColor(new Color(0xE2DCD9));
        for (int i = 0; i < 10; i++) {
            g.draw(new Arc2D.Double(w * (.3 + i * .04), h * (.3 + (i % 2) * .02), w * .05, h * .04, 0, -180, Arc2D.OPEN));
        }
        // bouquet blanco
        Color[] blancos = colores(Paleta.BLANCO);
        double cx = w * .5, cy = h * .6;
        for (int i = 0; i < 8; i++) {
            double a = Math.PI + i * Math.PI / 7;
            hoja(g, cx + Math.cos(a) * w * .2, cy + Math.sin(a) * h * .1 + h * .02, w * .15, w * .045, a, i % 2 == 0 ? VERDE_A : VERDE_B);
        }
        int[] cuenta = {8, 4, 1};
        double[] dist = {.95, .5, 0};
        for (int anillo = 0; anillo < 3; anillo++) {
            double giro = r.nextDouble();
            for (int i = 0; i < cuenta[anillo]; i++) {
                double a = giro + i * 2 * Math.PI / cuenta[anillo];
                rosa(g, cx + Math.cos(a) * w * .2 * dist[anillo], cy + Math.sin(a) * h * .12 * dist[anillo],
                        w * (anillo == 2 ? .1 : .085), blancos[r.nextInt(blancos.length)], r);
            }
        }
        relleno(g, cx, cy, w * .21, h * .13, 12, r);
        // manos
        g.setColor(piel);
        g.fill(new Ellipse2D.Double(w * .3, h * .66, w * .11, h * .07));
        g.fill(new Ellipse2D.Double(w * .59, h * .66, w * .11, h * .07));
        lazo(g, cx, h * .74, w * .06, new Color(0xF5F0EE));
    }

    // ---------------------------------------------------------------- REGALO
    private static void regalo(Graphics2D g, int w, int h) {
        Color rosa = new Color(0xF4A8BE);
        // globo corazón
        Path2D c = Iconos.corazon(w * .5, h * .06, w * .38, h * .34);
        g.setPaint(new GradientPaint((float) (w * .5), (float) (h * .06), new Color(0xFBC9D8), (float) (w * .8), (float) (h * .4), rosa));
        g.fill(c);
        g.setColor(new Color(255, 255, 255, 170));
        g.fill(new Ellipse2D.Double(w * .56, h * .1, w * .07, h * .05));
        g.setColor(new Color(0xB5A4A9));
        g.setStroke(new BasicStroke(1.2f));
        Path2D hilo = new Path2D.Double();
        hilo.moveTo(w * .69, h * .4);
        hilo.curveTo(w * .62, h * .5, w * .76, h * .56, w * .66, h * .68);
        g.draw(hilo);

        // caja de regalo
        double bx = w * .5, by = h * .66, bw = w * .38, bh = h * .28;
        g.setColor(new Color(0xFBE3E9));
        g.fill(new RoundRectangle2D.Double(bx, by, bw, bh, 6, 6));
        g.setColor(new Color(0xE9A9BC));
        g.fill(new RoundRectangle2D.Double(bx - w * .01, by - h * .035, bw + w * .02, h * .06, 6, 6));
        g.setColor(new Color(0xE8547E));
        g.fill(new RoundRectangle2D.Double(bx + bw * .44, by - h * .035, bw * .12, bh + h * .035, 2, 2));
        lazo(g, bx + bw / 2, by - h * .04, w * .06, new Color(0xE8547E));

        // oso de peluche
        Color pelo = new Color(0xE3C5A4), claro = new Color(0xF4E3CD), oscuro = new Color(0xB88F6A);
        double ox = w * .26, oy = h * .66;
        g.setColor(pelo);
        g.fill(circulo(ox - w * .13, oy + h * .22, w * .055));       // pies
        g.fill(circulo(ox + w * .13, oy + h * .22, w * .055));
        g.fill(new Ellipse2D.Double(ox - w * .17, oy + h * .02, w * .34, h * .25)); // cuerpo
        g.setColor(claro);
        g.fill(new Ellipse2D.Double(ox - w * .09, oy + h * .07, w * .18, h * .16));
        g.setColor(pelo);
        g.fill(circulo(ox - w * .19, oy + h * .07, w * .05));        // brazos
        g.fill(circulo(ox + w * .19, oy + h * .07, w * .05));
        g.fill(circulo(ox - w * .1, oy - h * .09, w * .05));         // orejas
        g.fill(circulo(ox + w * .1, oy - h * .09, w * .05));
        g.setColor(claro);
        g.fill(circulo(ox - w * .1, oy - h * .09, w * .028));
        g.fill(circulo(ox + w * .1, oy - h * .09, w * .028));
        g.setColor(pelo);
        g.fill(circulo(ox, oy - h * .02, w * .12));                  // cabeza
        g.setColor(claro);
        g.fill(new Ellipse2D.Double(ox - w * .055, oy - h * .02, w * .11, h * .075));
        g.setColor(oscuro);
        g.fill(circulo(ox - w * .04, oy - h * .04, w * .01));
        g.fill(circulo(ox + w * .04, oy - h * .04, w * .01));
        g.fill(new Ellipse2D.Double(ox - w * .015, oy - h * .02, w * .03, h * .02));
        lazo(g, ox, oy + h * .1, w * .035, new Color(0xE8547E));
    }

    // ---------------------------------------------------------------- escena: scooter de reparto
    /** Scooter rosa con una canasta de flores (banner de envío gratis). */
    public static void scooter(Graphics2D g0, int x, int y, int w, int h) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.translate(x, y);
        Color rosa = new Color(0xF08EAA), oscuro = new Color(0xD36B8C);
        // sombra
        g.setColor(new Color(0, 0, 0, 28));
        g.fill(new Ellipse2D.Double(w * .1, h * .92, w * .8, h * .07));
        // ruedas
        for (double rx : new double[]{.24, .78}) {
            g.setColor(new Color(0x3A3A3A));
            g.fill(circulo(w * rx, h * .8, h * .14));
            g.setColor(new Color(0xF6D9E1));
            g.fill(circulo(w * rx, h * .8, h * .075));
        }
        // carrocería
        Path2D cuerpo = new Path2D.Double();
        cuerpo.moveTo(w * .14, h * .62);
        cuerpo.curveTo(w * .2, h * .45, w * .5, h * .5, w * .52, h * .66);
        cuerpo.lineTo(w * .64, h * .66);
        cuerpo.curveTo(w * .66, h * .45, w * .7, h * .34, w * .76, h * .3);
        cuerpo.lineTo(w * .82, h * .36);
        cuerpo.curveTo(w * .8, h * .5, w * .8, h * .62, w * .84, h * .76);
        cuerpo.lineTo(w * .7, h * .76);
        cuerpo.curveTo(w * .62, h * .74, w * .5, h * .78, w * .4, h * .78);
        cuerpo.lineTo(w * .24, h * .78);
        cuerpo.curveTo(w * .14, h * .74, w * .12, h * .68, w * .14, h * .62);
        cuerpo.closePath();
        g.setPaint(new GradientPaint(0, (float) (h * .3), mezcla(rosa, Color.WHITE, .3), 0, (float) (h * .8), rosa));
        g.fill(cuerpo);
        g.setColor(oscuro);
        g.setStroke(new BasicStroke(1.2f));
        g.draw(cuerpo);
        // asiento
        g.setColor(new Color(0xF8DCE4));
        g.fill(new RoundRectangle2D.Double(w * .2, h * .48, w * .3, h * .08, 8, 8));
        // manubrio
        g.setColor(new Color(0x555555));
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(w * .76, h * .3, w * .74, h * .18));
        g.draw(new Line2D.Double(w * .68, h * .17, w * .8, h * .19));
        // faro
        g.setColor(new Color(0xFFF2B8));
        g.fill(circulo(w * .82, h * .36, h * .04));
        // canasta con flores
        RoundRectangle2D cesta = new RoundRectangle2D.Double(w * .06, h * .3, w * .22, h * .16, 6, 6);
        g.setColor(new Color(0xFBF0F2));
        g.fill(cesta);
        g.setColor(new Color(0xE3B9C4));
        g.draw(cesta);
        Random r = new Random(4);
        Color[] col = colores(Paleta.ROSA);
        hoja(g, w * .17, h * .32, w * .12, w * .03, Math.toRadians(-150), VERDE_A);
        hoja(g, w * .17, h * .32, w * .12, w * .03, Math.toRadians(-30), VERDE_B);
        rosa(g, w * .11, h * .25, w * .045, col[0], r);
        rosa(g, w * .18, h * .21, w * .05, col[1], r);
        rosa(g, w * .25, h * .26, w * .045, col[2], r);
        g.dispose();
    }

    /** Tarjeta de felicitación apoyada (banner "tarjeta de regalo"). */
    public static void tarjeta(Graphics2D g0, int x, int y, int w, int h) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.translate(x, y);
        g.rotate(Math.toRadians(-8), w * .5, h * .5);
        g.setColor(new Color(0, 0, 0, 28));
        g.fill(new RoundRectangle2D.Double(w * .07, h * .1, w * .8, h * .84, 8, 8));
        g.setColor(Color.WHITE);
        g.fill(new RoundRectangle2D.Double(w * .04, h * .06, w * .8, h * .84, 8, 8));
        g.setColor(new Color(0xE7D9DC));
        g.setStroke(new BasicStroke(1f));
        g.draw(new RoundRectangle2D.Double(w * .04, h * .06, w * .8, h * .84, 8, 8));
        g.setColor(new Color(0xEBC9D2));
        for (int i = 0; i < 4; i++) {
            g.draw(new Line2D.Double(w * .14, h * (.36 + i * .1), w * (.62 - (i == 3 ? .2 : 0)), h * (.36 + i * .1)));
        }
        g.setColor(new Color(0xE8547E));
        g.fill(Iconos.corazon(w * .14, h * .15, w * .12, h * .11));
        g.dispose();
    }
}
