package com.florencia.ui;

import com.florencia.controlador.CarritoController;
import com.florencia.controlador.CatalogoController;
import com.florencia.controlador.SesionController;
import com.florencia.modelo.Categoria;
import com.florencia.modelo.Paleta;
import com.florencia.modelo.Producto;
import com.florencia.modelo.TipoProducto;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Página de inicio: hero, beneficios, ramos populares, categorías, promociones. */
public class HomePanel extends JPanel {

    private final MainFrame ventana;
    private final CatalogoController catalogoController;
    private final CarritoController carritoController;
    private final SesionController sesionController;

    public HomePanel(MainFrame ventana, CatalogoController catalogoController,
                     CarritoController carritoController, SesionController sesionController) {
        this.ventana = ventana;
        this.catalogoController = catalogoController;
        this.carritoController = carritoController;
        this.sesionController = sesionController;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Tema.BLANCO);

        add(envolver(new Hero(), 0, 0, 0));
        add(envolver(construirBeneficios(), 22, 0, 0));
        add(envolver(construirPopulares(), 34, 0, 0));
        add(envolver(construirCategorias(), 34, 0, 0));
        add(envolver(construirPromos(), 34, 0, 36));
    }

    private JPanel envolver(JComponent c, int arriba, int izq, int abajo) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(arriba, 40, abajo, 40));
        p.add(c, BorderLayout.CENTER);
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height + 2000));
        return p;
    }

    // ------------------------------------------------------------ componente: ilustración sin fondo
    private static class Arte extends JComponent {
        private final Paleta paleta;
        private final TipoProducto tipo;
        private final long semilla;
        private final int modo;   // 0 = ramo/producto, 1 = scooter, 2 = tarjeta

        Arte(Paleta paleta, TipoProducto tipo, long semilla, int modo, int ancho, int alto) {
            this.paleta = paleta;
            this.tipo = tipo;
            this.semilla = semilla;
            this.modo = modo;
            setPreferredSize(new Dimension(ancho, alto));
            setMinimumSize(new Dimension(ancho, alto));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            if (modo == 1) {
                ArteFloral.scooter(g2, 0, 0, getWidth(), getHeight());
            } else if (modo == 2) {
                ArteFloral.tarjeta(g2, 0, 0, getWidth(), getHeight());
            } else {
                ArteFloral.pintar(g2, 0, 0, getWidth(), getHeight(), paleta, tipo, semilla);
            }
            g2.dispose();
        }
    }

    // ------------------------------------------------------------ hero
    private class Hero extends PanelRedondeado {
        private final String[][] textos = {
            {"Regala emociones<br>con flores frescas", "Ramos para cualquier ocasión<br>con delivery en Lima y alrededores", "Elegir ramo"},
            {"Peonías de temporada<br>en su mejor momento", "Volúmenes suaves y aroma delicado<br>para sorprender a quien más quieres", "Ver peonías"},
            {"Flores en caja<br>listas para regalar", "Cajas redondas con rosas y peonías<br>y entrega el mismo día", "Ver cajas"},
            {"Tulipanes de primavera<br>frescos todo el año", "Monoramos sencillos y elegantes<br>desde S/ 79.90", "Ver monoramos"}
        };
        private final Paleta[] paletas = {Paleta.MIXTO, Paleta.PEONIA, Paleta.ROSA, Paleta.TULIPAN};
        private final TipoProducto[] tipos = {TipoProducto.RAMO, TipoProducto.RAMO, TipoProducto.CAJA, TipoProducto.MONORAMO};
        private int actual = 0;
        private final JLabel titulo = new JLabel();
        private final JLabel subtitulo = new JLabel();
        private final BotonRedondeado boton = new BotonRedondeado("Elegir ramo", 10);
        private final JPanel contenedorArte = new JPanel(new BorderLayout());
        private final JPanel puntos = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        private final Timer reloj;

        Hero() {
            super(22, null, null, new BorderLayout());
            conDegradado(Tema.HERO_A, Tema.HERO_B);
            setPreferredSize(new Dimension(1000, 320));

            JPanel izq = new JPanel(new GridBagLayout());
            izq.setOpaque(false);
            izq.setBorder(BorderFactory.createEmptyBorder(0, 52, 0, 0));
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.anchor = GridBagConstraints.WEST;
            titulo.setFont(Tema.serif(Font.PLAIN, 38f));
            titulo.setForeground(Tema.TEXTO);
            subtitulo.setFont(Tema.sans(Font.PLAIN, 15f));
            subtitulo.setForeground(Tema.TEXTO);
            boton.conRelleno(30, 13);
            c.gridy = 0;
            izq.add(titulo, c);
            c.gridy = 1;
            c.insets = new java.awt.Insets(16, 0, 26, 0);
            izq.add(subtitulo, c);
            c.gridy = 2;
            c.insets = new java.awt.Insets(0, 0, 0, 0);
            izq.add(boton, c);
            add(izq, BorderLayout.WEST);
            add(contenedorArte, BorderLayout.CENTER);
            contenedorArte.setOpaque(false);

            puntos.setOpaque(false);
            puntos.setBorder(BorderFactory.createEmptyBorder(0, 52, 18, 0));
            add(puntos, BorderLayout.SOUTH);

            boton.addActionListener(e -> {
                if (actual == 2) {
                    ventana.mostrarCatalogo(categoriaPorTipo(TipoProducto.CAJA), "");
                } else if (actual == 3) {
                    ventana.mostrarCatalogo(categoriaPorTipo(TipoProducto.MONORAMO), "");
                } else {
                    ventana.mostrarCatalogo(categoriaPorTipo(TipoProducto.RAMO), "");
                }
            });
            mostrar(0);
            reloj = new Timer(6000, e -> mostrar((actual + 1) % textos.length));
            reloj.start();
        }

        private void mostrar(int i) {
            actual = i;
            titulo.setText("<html>" + textos[i][0] + "</html>");
            subtitulo.setText("<html>" + textos[i][1] + "</html>");
            boton.setText(textos[i][2]);
            contenedorArte.removeAll();
            Arte arte = new Arte(paletas[i], tipos[i], 11 + i * 5, 0, 310, 268);
            JPanel margen = new JPanel(new GridBagLayout());
            margen.setOpaque(false);
            margen.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 60));
            margen.add(arte);
            contenedorArte.add(margen, BorderLayout.CENTER);
            contenedorArte.revalidate();
            contenedorArte.repaint();

            puntos.removeAll();
            for (int k = 0; k < textos.length; k++) {
                final int destino = k;
                JComponent punto = new JComponent() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(destino == actual ? Tema.ROSA : new Color(0xF2B5C4));
                        g2.fill(new Ellipse2D.Double(0, 0, 8, 8));
                        g2.dispose();
                    }
                };
                punto.setPreferredSize(new Dimension(8, 8));
                punto.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
                punto.addMouseListener(new MouseAdapter() {
                    @Override public void mouseClicked(MouseEvent e) { reloj.restart(); mostrar(destino); }
                });
                puntos.add(punto);
            }
            puntos.revalidate();
            puntos.repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setClip(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 22, 22));
            g.setColor(new Color(255, 255, 255, 70));
            g.fill(new Ellipse2D.Double(getWidth() * .52, -getHeight() * .25, getHeight() * 1.5, getHeight() * 1.5));
            g.setColor(new Color(255, 255, 255, 50));
            g.fill(new Ellipse2D.Double(getWidth() * .3, getHeight() * .55, getHeight() * .7, getHeight() * .7));
            g.dispose();
        }

        @Override
        public void removeNotify() {
            reloj.stop();
            super.removeNotify();
        }
    }

    private Categoria categoriaPorTipo(TipoProducto tipo) {
        for (Categoria c : catalogoController.listarCategorias()) {
            if (c.getArteTipo() == tipo) {
                return c;
            }
        }
        return null;
    }

    // ------------------------------------------------------------ beneficios
    private JComponent construirBeneficios() {
        PanelRedondeado p = new PanelRedondeado(14, Tema.BLANCO, Tema.BORDE, new GridLayout(1, 4, 10, 0));
        p.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        p.add(beneficio(Iconos.Tipo.CAMION, "Delivery rápido", "Entrega desde 90 minutos<br>en Lima y alrededores"));
        p.add(beneficio(Iconos.Tipo.FLOR, "Flores frescas", "Llegadas diarias<br>directo de las plantaciones"));
        p.add(beneficio(Iconos.Tipo.ESCUDO, "Garantía de calidad", "7 días de cambio<br>o devolución del ramo"));
        p.add(beneficio(Iconos.Tipo.TARJETA, "Pago cómodo", "En línea y en efectivo<br>al recibir"));
        return p;
    }

    private JPanel beneficio(Iconos.Tipo icono, String titulo, String texto) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        p.setOpaque(false);
        JLabel ic = new JLabel(Iconos.crear(icono, 32, Tema.ROSA));
        ic.setVerticalAlignment(JLabel.TOP);
        p.add(ic);
        p.add(Ui.etiqueta("<html><b style='font-size:11px'>" + titulo + "</b><br><span style='font-size:9.5px;color:#777777'>"
                + texto + "</span></html>", Tema.sans(Font.PLAIN, 12f), Tema.TEXTO));
        return p;
    }

    // ------------------------------------------------------------ populares
    private JComponent construirPopulares() {
        JPanel seccion = new JPanel(new BorderLayout(0, 18));
        seccion.setOpaque(false);
        seccion.add(encabezado("Ramos populares", () -> ventana.mostrarCatalogo(null, "")), BorderLayout.NORTH);

        List<Producto> populares = catalogoController.listarPopulares(5);
        JPanel fila = new JPanel(new GridLayout(1, 5, 18, 0));
        fila.setOpaque(false);
        for (Producto p : populares) {
            fila.add(new TarjetaProducto(ventana, catalogoController, carritoController, sesionController, p, null));
        }
        for (int i = populares.size(); i < 5; i++) {
            JPanel vacio = new JPanel();
            vacio.setOpaque(false);
            fila.add(vacio);
        }
        seccion.add(fila, BorderLayout.CENTER);
        return seccion;
    }

    private JPanel encabezado(String titulo, Runnable verTodo) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(Ui.etiqueta(titulo, Tema.sans(Font.BOLD, 22f), Tema.TEXTO), BorderLayout.WEST);
        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        der.setOpaque(false);
        der.add(Ui.enlace("Ver todo", verTodo));
        der.add(new JLabel(Iconos.crear(Iconos.Tipo.FLECHA, 16, Tema.ROSA)));
        p.add(der, BorderLayout.EAST);
        return p;
    }

    // ------------------------------------------------------------ categorías
    private JComponent construirCategorias() {
        JPanel seccion = new JPanel(new BorderLayout(0, 18));
        seccion.setOpaque(false);
        seccion.add(encabezado("Categorías", () -> ventana.mostrarCatalogo(null, "")), BorderLayout.NORTH);

        List<Categoria> categorias = catalogoController.listarCategorias();
        JPanel fila = new JPanel(new GridLayout(1, 6, 16, 0));
        fila.setOpaque(false);
        for (Categoria cat : categorias) {
            PanelRedondeado tarjeta = new PanelRedondeado(14, Tema.BLANCO, Tema.BORDE, new BorderLayout());
            tarjeta.conSombra(true);
            tarjeta.setBorder(BorderFactory.createEmptyBorder(1, 1, 4, 4));
            ImagenProducto img = new ImagenProducto(cat.getArtePaleta(), cat.getArteTipo(), cat.getId() * 3L, null, 150, 150, 13);
            img.alHacerClick(() -> ventana.mostrarCatalogo(cat, ""));
            tarjeta.add(img, BorderLayout.CENTER);
            JLabel nombre = Ui.etiqueta(cat.getNombre(), Tema.sans(Font.BOLD, 13f), Tema.TEXTO);
            nombre.setHorizontalAlignment(JLabel.CENTER);
            nombre.setBorder(BorderFactory.createEmptyBorder(11, 0, 11, 0));
            tarjeta.add(nombre, BorderLayout.SOUTH);
            fila.add(tarjeta);
        }
        seccion.add(fila, BorderLayout.CENTER);
        return seccion;
    }

    // ------------------------------------------------------------ promociones
    private JComponent construirPromos() {
        JPanel fila = new JPanel(new GridLayout(1, 3, 18, 0));
        fila.setOpaque(false);
        fila.add(promoSuscripcion());
        fila.add(promo("Delivery gratis", "desde S/ 120",
                "Delivery en Lima<br>gratis desde S/ 120", new Arte(Paleta.ROSA, TipoProducto.RAMO, 1, 1, 190, 140)));
        fila.add(promo("Tarjeta de regalo", "con tu dedicatoria",
                "Agrega una tarjeta con tu<br>mensaje al ramo", new Arte(Paleta.MIXTO, TipoProducto.MONORAMO, 3, 2, 150, 140)));
        return fila;
    }

    private PanelRedondeado base() {
        PanelRedondeado p = new PanelRedondeado(16, null, null, new BorderLayout());
        p.conDegradado(Tema.ROSA_CLARO, new Color(0xFAEBEE));
        p.setPreferredSize(new Dimension(300, 178));
        p.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 16));
        return p;
    }

    private JPanel promo(String t1, String t2, String detalle, JComponent arte) {
        PanelRedondeado p = base();
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel a = Ui.etiqueta(t1, Tema.sans(Font.BOLD, 18f), Tema.TEXTO);
        JLabel b = Ui.etiqueta(t2, Tema.sans(Font.BOLD, 15f), Tema.TEXTO);
        JLabel c = Ui.etiqueta("<html><span style='font-size:10px;color:#777777'>" + detalle + "</span></html>", Tema.sans(Font.PLAIN, 11f), Tema.GRIS);
        a.setAlignmentX(LEFT_ALIGNMENT);
        b.setAlignmentX(LEFT_ALIGNMENT);
        c.setAlignmentX(LEFT_ALIGNMENT);
        textos.add(a);
        textos.add(b);
        textos.add(Ui.espacioV(10));
        textos.add(c);
        p.add(textos, BorderLayout.CENTER);
        p.add(arte, BorderLayout.EAST);
        return p;
    }

    private JPanel promoSuscripcion() {
        PanelRedondeado p = base();
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel a = Ui.etiqueta("10% de descuento", Tema.sans(Font.BOLD, 18f), Tema.TEXTO);
        JLabel b = Ui.etiqueta("en tu primer pedido", Tema.sans(Font.BOLD, 15f), Tema.TEXTO);
        JLabel c = Ui.etiqueta("<html><span style='font-size:10px;color:#777777'>Suscríbete al boletín y<br>recibe tu código</span></html>",
                Tema.sans(Font.PLAIN, 11f), Tema.GRIS);
        a.setAlignmentX(LEFT_ALIGNMENT);
        b.setAlignmentX(LEFT_ALIGNMENT);
        c.setAlignmentX(LEFT_ALIGNMENT);
        textos.add(a);
        textos.add(b);
        textos.add(Ui.espacioV(8));
        textos.add(c);
        textos.add(Ui.espacioV(10));

        CampoTexto correo = new CampoTexto("Tu correo", null, 10);
        correo.setPreferredSize(new Dimension(150, 34));
        BotonRedondeado enviar = new BotonRedondeado("", Iconos.crear(Iconos.Tipo.FLECHA, 16, Tema.BLANCO), 8).conRelleno(10, 8);
        enviar.setPreferredSize(new Dimension(36, 34));
        Runnable suscribir = () -> {
            try {
                boolean nueva = catalogoController.suscribir(correo.getText());
                Aviso.mostrar(ventana, nueva ? "¡Listo! Usa el código FLOR10 en tu primer pedido"
                        : "Ya estabas suscrito. Tu código es FLOR10");
                correo.setText("");
            } catch (RuntimeException ex) {
                ventana.mostrarError(ex);
            }
        };
        enviar.addActionListener(e -> suscribir.run());
        correo.addActionListener(e -> suscribir.run());
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        fila.setOpaque(false);
        fila.add(correo);
        fila.add(enviar);
        fila.setAlignmentX(LEFT_ALIGNMENT);
        textos.add(fila);
        p.add(textos, BorderLayout.CENTER);
        p.add(new Arte(Paleta.ROSA, TipoProducto.RAMO, 8, 0, 120, 140), BorderLayout.EAST);
        return p;
    }
}
