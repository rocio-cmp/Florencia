package com.florencia.ui;

import com.florencia.modelo.Paleta;
import com.florencia.modelo.TipoProducto;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import javax.swing.JComponent;

/**
 * Muestra la imagen de un producto: si existe /img/&lt;nombre&gt; en los recursos usa esa foto;
 * si no, dibuja la ilustración floral con {@link ArteFloral}. Opcionalmente dibuja el
 * corazón de favoritos arriba a la derecha.
 */
public class ImagenProducto extends JComponent {

    private final Paleta paleta;
    private final TipoProducto tipo;
    private final long semilla;
    private final int arcoSuperior;
    private final BufferedImage foto;
    private boolean redondoCompleto;
    private boolean corazonVisible;
    private boolean favorito;
    private Runnable alClickCorazon;
    private Runnable alClick;
    private final Dimension tamano;

    public ImagenProducto(Paleta paleta, TipoProducto tipo, long semilla, String archivoImagen,
                          int ancho, int alto, int arcoSuperior) {
        this.paleta = paleta;
        this.tipo = tipo;
        this.semilla = semilla;
        this.arcoSuperior = arcoSuperior;
        this.tamano = new Dimension(ancho, alto);
        this.foto = cargar(archivoImagen);
        setOpaque(false);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (corazonVisible && corazon().contains(e.getPoint()) && alClickCorazon != null) {
                    alClickCorazon.run();
                } else if (alClick != null) {
                    alClick.run();
                }
            }
        });
    }

    private static BufferedImage cargar(String archivo) {
        if (archivo == null || archivo.trim().isEmpty()) {
            return null;
        }
        try (InputStream in = ImagenProducto.class.getResourceAsStream("/img/" + archivo.trim())) {
            return in == null ? null : ImageIO.read(in);
        } catch (IOException e) {
            return null;
        }
    }

    public ImagenProducto conCorazon(boolean favorito, Runnable alClickCorazon) {
        this.corazonVisible = true;
        this.favorito = favorito;
        this.alClickCorazon = alClickCorazon;
        return this;
    }

    /** Redondea también las esquinas inferiores (miniaturas). */
    public ImagenProducto todasLasEsquinas() {
        this.redondoCompleto = true;
        return this;
    }

    public ImagenProducto alHacerClick(Runnable r) {
        this.alClick = r;
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return this;
    }

    public void setFavorito(boolean f) {
        this.favorito = f;
        repaint();
    }

    private Ellipse2D corazon() {
        return new Ellipse2D.Double(getWidth() - 38, 10, 28, 28);
    }

    @Override
    public Dimension getPreferredSize() {
        return tamano;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        int w = getWidth(), h = getHeight();
        // recorte con esquinas superiores redondeadas (las inferiores quedan rectas)
        g.setClip(new RoundRectangle2D.Double(0, 0, w, h + (redondoCompleto ? 0 : arcoSuperior), arcoSuperior, arcoSuperior));
        if (foto != null) {
            double escala = Math.max((double) w / foto.getWidth(), (double) h / foto.getHeight());
            int fw = (int) (foto.getWidth() * escala), fh = (int) (foto.getHeight() * escala);
            g.drawImage(foto, (w - fw) / 2, (h - fh) / 2, fw, fh, null);
        } else {
            Color base = ArteFloral.fondo(paleta);
            g.setPaint(new GradientPaint(0, 0, base.brighter(), 0, h, base));
            g.fillRect(0, 0, w, h);
            ArteFloral.pintar(g, 0, 0, w, h, paleta, tipo, semilla);
        }
        g.setClip(null);
        if (corazonVisible) {
            Ellipse2D c = corazon();
            g.setColor(Color.WHITE);
            g.fill(c);
            Iconos.dibujar(g, Iconos.Tipo.CORAZON, c.getX() + 6, c.getY() + 6, 16,
                    favorito ? Tema.ROSA : new Color(0x555555), favorito);
        }
        g.dispose();
    }
}
