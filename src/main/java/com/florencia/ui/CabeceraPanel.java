package com.florencia.ui;

import com.florencia.controlador.CarritoController;
import com.florencia.controlador.CatalogoController;
import com.florencia.controlador.SesionController;
import com.florencia.modelo.Categoria;
import com.florencia.observador.Observador;
import com.florencia.modelo.Carrito;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;

/** Barra superior (dirección, delivery, teléfono) y cabecera principal (logo, catálogo, búsqueda, cuenta, carrito). */
public class CabeceraPanel extends JPanel {

    private final MainFrame ventana;
    private final CatalogoController catalogoController;
    private final SesionController sesionController;
    private final CarritoController carritoController;
    private final CampoTexto buscador;
    private final JLabel textoCuenta;
    private final Insignia insignia = new Insignia();
    /** Observador del carrito: actualiza el número rosado de la cabecera. */
    private final Observador<Carrito> observadorCarrito = carrito -> insignia.setNumero(carrito.cantidadTotal());

    public CabeceraPanel(MainFrame ventana, CatalogoController catalogoController,
                         SesionController sesionController, CarritoController carritoController) {
        this.ventana = ventana;
        this.catalogoController = catalogoController;
        this.sesionController = sesionController;
        this.carritoController = carritoController;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Tema.BLANCO);

        buscador = new CampoTexto("Buscar ramos y flores...", Iconos.crear(Iconos.Tipo.LUPA, 16, new Color(0x777777)), 40);
        textoCuenta = Ui.etiqueta("Cuenta", Tema.sans(Font.PLAIN, 13f), Tema.TEXTO);

        add(construirBarraSuperior());
        add(construirCabecera());
        carritoController.obtenerCarrito().agregarObservador(observadorCarrito);   // OBSERVER
    }

    // ------------------------------------------------------------ barra superior
    private JPanel construirBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Tema.ROSA_PALIDO);
        barra.setBorder(BorderFactory.createEmptyBorder(7, 40, 7, 40));

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 22, 0));
        izq.setOpaque(false);
        izq.add(itemIcono(Iconos.Tipo.PIN, "Lima, Av. Las Flores 15"));
        izq.add(itemIcono(Iconos.Tipo.RELOJ, "Delivery 24/7"));

        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 26, 0));
        der.setOpaque(false);
        der.add(enlaceBarra("Nosotros"));
        der.add(enlaceBarra("Delivery y pago"));
        der.add(enlaceBarra("Contacto"));

        barra.add(izq, BorderLayout.WEST);
        barra.add(der, BorderLayout.EAST);
        return barra;
    }

    private JPanel itemIcono(Iconos.Tipo tipo, String texto) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        p.setOpaque(false);
        p.add(new JLabel(Iconos.crear(tipo, 15, Tema.ROSA)));
        p.add(Ui.etiqueta(texto, Tema.sans(Font.PLAIN, 12f), Tema.TEXTO));
        return p;
    }

    private JLabel enlaceBarra(String texto) {
        JLabel l = Ui.etiqueta(texto, Tema.sans(Font.PLAIN, 12f), Tema.TEXTO);
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return l;
    }

    // ------------------------------------------------------------ cabecera principal
    private JPanel construirCabecera() {
        JPanel fila = new JPanel(new GridBagLayout());
        fila.setBackground(Tema.BLANCO);
        fila.setBorder(BorderFactory.createEmptyBorder(16, 40, 16, 40));
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.anchor = GridBagConstraints.CENTER;

        c.gridx = 0;
        fila.add(construirLogo(), c);

        BotonRedondeado catalogo = new BotonRedondeado("Catálogo", Iconos.crear(Iconos.Tipo.MENU, 18, Tema.BLANCO), 10);
        catalogo.addActionListener(e -> mostrarMenuCategorias(catalogo));
        c.gridx = 1;
        c.insets = new Insets(0, 38, 0, 18);
        fila.add(catalogo, c);

        buscador.addActionListener(e -> ventana.mostrarCatalogo(null, buscador.getText()));
        buscador.setPreferredSize(new Dimension(300, 40));
        c.gridx = 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 0, 40);
        fila.add(buscador, c);

        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        c.insets = new Insets(0, 0, 0, 30);
        c.gridx = 3;
        fila.add(accion(Iconos.crear(Iconos.Tipo.USUARIO, 21, Tema.TEXTO), textoCuenta, this::alPulsarCuenta, null), c);
        c.gridx = 4;
        fila.add(accion(Iconos.crear(Iconos.Tipo.CORAZON, 21, Tema.TEXTO), Ui.etiqueta("Favoritos", Tema.sans(Font.PLAIN, 13f), Tema.TEXTO),
                ventana::mostrarFavoritos, null), c);
        c.gridx = 5;
        c.insets = new Insets(0, 0, 0, 0);
        fila.add(accion(Iconos.crear(Iconos.Tipo.CARRITO, 21, Tema.TEXTO), Ui.etiqueta("Carrito", Tema.sans(Font.PLAIN, 13f), Tema.TEXTO),
                ventana::mostrarCarrito, insignia), c);
        return fila;
    }

    private JPanel construirLogo() {
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        logo.setOpaque(false);
        logo.add(new JLabel(Iconos.crear(Iconos.Tipo.ROSA, 46, Tema.ROSA)));
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel nombre = Ui.etiqueta("Florencia", Tema.serif(Font.PLAIN, 30f), Tema.TEXTO);
        JLabel lema = Ui.etiqueta("flores con amor", Tema.sans(Font.PLAIN, 11.5f), Tema.GRIS);
        textos.add(nombre);
        textos.add(lema);
        logo.add(textos);
        logo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logo.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { ventana.mostrarInicio(); }
        });
        return logo;
    }

    private JPanel accion(Icon icono, JLabel texto, Runnable alClick, JComponent extra) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        p.setOpaque(false);
        p.add(new JLabel(icono));
        p.add(texto);
        if (extra != null) {
            p.add(extra);
        }
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter ma = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { alClick.run(); }
        };
        p.addMouseListener(ma);
        for (java.awt.Component hijo : p.getComponents()) {
            hijo.addMouseListener(ma);
        }
        return p;
    }

    // ------------------------------------------------------------ comportamiento
    private void mostrarMenuCategorias(JComponent origen) {
        JPopupMenu menu = new JPopupMenu();
        menu.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        menu.setBackground(Tema.BLANCO);
        JMenuItem todos = new JMenuItem("Todos los productos");
        todos.addActionListener(e -> ventana.mostrarCatalogo(null, ""));
        estilizar(todos);
        menu.add(todos);
        for (Categoria cat : catalogoController.listarCategorias()) {
            JMenuItem item = new JMenuItem(cat.getNombre());
            item.addActionListener(e -> ventana.mostrarCatalogo(cat, ""));
            estilizar(item);
            menu.add(item);
        }
        menu.show(origen, 0, origen.getHeight() + 4);
    }

    private void estilizar(JMenuItem item) {
        item.setFont(Tema.sans(Font.PLAIN, 13f));
        item.setBackground(Tema.BLANCO);
        item.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 28));
    }

    private void alPulsarCuenta() {
        if (!sesionController.haySesion()) {
            ventana.pedirSesion();
            return;
        }
        JPopupMenu menu = new JPopupMenu();
        menu.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        JMenuItem pedidos = new JMenuItem("Mis pedidos");
        pedidos.addActionListener(e -> ventana.mostrarPedidos());
        estilizar(pedidos);
        menu.add(pedidos);
        if (sesionController.esAdministrador()) {
            JMenuItem admin = new JMenuItem("Panel de administración");
            admin.addActionListener(e -> ventana.abrirAdmin());
            estilizar(admin);
            menu.add(admin);
        }
        JMenuItem salir = new JMenuItem("Cerrar sesión");
        salir.addActionListener(e -> ventana.cerrarSesion());
        estilizar(salir);
        menu.add(salir);
        menu.show(textoCuenta, 0, textoCuenta.getHeight() + 14);
    }

    /** Actualiza el texto "Cuenta" / "Hola, Ana" según la sesión. */
    public void refrescarCuenta() {
        textoCuenta.setText(sesionController.haySesion() ? "Hola, " + sesionController.usuarioActual().getPrimerNombre() : "Cuenta");
    }

    public void limpiarBusqueda() {
        buscador.setText("");
    }

    @Override
    public void removeNotify() {
        carritoController.obtenerCarrito().quitarObservador(observadorCarrito);
        super.removeNotify();
    }

    // ------------------------------------------------------------ insignia rosada del carrito
    private static class Insignia extends JComponent {
        private int numero;

        void setNumero(int n) {
            numero = n;
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(21, 21);
        }

        @Override
        protected void paintComponent(java.awt.Graphics g0) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) g0.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(Tema.ROSA);
            g.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g.setColor(Color.WHITE);
            g.setFont(Tema.sans(Font.BOLD, 11f));
            String t = String.valueOf(numero);
            java.awt.FontMetrics fm = g.getFontMetrics();
            g.drawString(t, (getWidth() - fm.stringWidth(t)) / 2, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }
}