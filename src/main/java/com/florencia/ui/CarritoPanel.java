package com.florencia.ui;

import com.florencia.modelo.ResumenPrecio;
import com.florencia.controlador.CarritoController;
import com.florencia.modelo.Producto;
import com.florencia.controlador.SesionController;
import com.florencia.observador.Observador;
import com.florencia.modelo.Carrito;
import com.florencia.modelo.LineaCarrito;
import com.florencia.util.Formato;
import com.florencia.util.NegocioException;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Carrito de compras con resumen (subtotal, cupón, envío y total). Se refresca solo gracias al Observer. */
public class CarritoPanel extends JPanel {

    private final MainFrame ventana;
    private final CarritoController carritoController;
    private final SesionController sesionController;
    private String cupon = "";
    private final Observador<Carrito> observador = carrito -> reconstruir();

    public CarritoPanel(MainFrame ventana,
            CarritoController carritoController,
            SesionController sesionController) {

        this.ventana = ventana;
        this.carritoController = carritoController;
        this.sesionController = sesionController;

        setLayout(new BorderLayout(0, 20));
        setBackground(Tema.BLANCO);
        setBorder(BorderFactory.createEmptyBorder(28, 40, 44, 40));

        carritoController.obtenerCarrito().agregarObservador(observador);
        reconstruir();
    }

    private void reconstruir() {
        removeAll();
        add(Ui.tituloSerif("Carrito de compras", 30f), BorderLayout.NORTH);
        Carrito carrito = carritoController.obtenerCarrito();
        if (carrito.estaVacio()) {
            JPanel vacio = new JPanel(new GridBagLayout());
            vacio.setOpaque(false);
            vacio.setBorder(BorderFactory.createEmptyBorder(50, 0, 50, 0));
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            vacio.add(new JLabel(Iconos.crear(Iconos.Tipo.CARRITO, 64, new java.awt.Color(0xF0B8C6))), c);
            c.insets = new java.awt.Insets(14, 0, 18, 0);
            vacio.add(Ui.etiqueta("Tu carrito está vacío", Tema.sans(Font.BOLD, 17f), Tema.TEXTO), c);
            BotonRedondeado ir = new BotonRedondeado("Ver el catálogo", 12).conRelleno(26, 12);
            ir.addActionListener(e -> ventana.mostrarCatalogo(null, ""));
            c.insets = new java.awt.Insets(0, 0, 0, 0);
            vacio.add(ir, c);
            add(vacio, BorderLayout.CENTER);
        } else {
            JPanel cuerpo = new JPanel(new BorderLayout(26, 0));
            cuerpo.setOpaque(false);
            cuerpo.add(construirLineas(carrito), BorderLayout.CENTER);
            cuerpo.add(construirResumen(carrito), BorderLayout.EAST);
            add(cuerpo, BorderLayout.CENTER);
        }
        revalidate();
        repaint();
    }

    // ------------------------------------------------------------ líneas
    private JPanel construirLineas(Carrito carrito) {
        JPanel lista = new JPanel();
        lista.setOpaque(false);
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        for (LineaCarrito linea : carrito.getLineas()) {
            lista.add(fila(carrito, linea));
            lista.add(Ui.espacioV(12));
        }
        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.setOpaque(false);
        envoltorio.add(lista, BorderLayout.NORTH);
        return envoltorio;
    }

    private JPanel fila(Carrito carrito, LineaCarrito linea) {
        Producto p = linea.getItem().getProductoBase();
        PanelRedondeado fila = new PanelRedondeado(14, Tema.BLANCO, Tema.BORDE, new BorderLayout(16, 0));
        fila.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 18));
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        ImagenProducto img = new ImagenProducto(p.getPaleta(), p.getTipo(), p.getId(), p.getImagen(), 86, 86, 12).todasLasEsquinas();
        fila.add(img, BorderLayout.WEST);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel nombre = Ui.etiqueta("<html><body style='width:300px'>" + linea.getItem().getDescripcion() + "</body></html>",
                Tema.sans(Font.BOLD, 14f), Tema.TEXTO);
        textos.add(nombre);
        textos.add(Ui.espacioV(6));
        textos.add(Ui.etiqueta(Formato.dinero(linea.getItem().getPrecio()) + " c/u", Tema.sans(Font.PLAIN, 12.5f), Tema.GRIS));
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        centro.add(textos);
        fila.add(centro, BorderLayout.CENTER);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        derecha.setOpaque(false);
        derecha.add(boton("−", () -> carritoController.cambiarCantidad(linea, linea.getCantidad() - 1)));
        derecha.add(Ui.etiqueta(String.valueOf(linea.getCantidad()), Tema.sans(Font.BOLD, 15f), Tema.TEXTO));
        derecha.add(boton("+", () -> {
            if (linea.getCantidad() >= p.getStock()) {
                Aviso.mostrar(ventana, "Solo quedan " + p.getStock() + " unidades");
            } else {
                carritoController.cambiarCantidad(linea, linea.getCantidad() + 1);
            }
        }));
        JLabel subtotal = Ui.etiqueta(Formato.dinero(linea.getSubtotal()), Tema.sans(Font.BOLD, 15f), Tema.TEXTO);
        subtotal.setPreferredSize(new Dimension(100, 20));
        subtotal.setHorizontalAlignment(JLabel.RIGHT);
        derecha.add(subtotal);
        derecha.add(Ui.enlace("Quitar", () -> carritoController.quitarProducto(linea)));
        JPanel envoltura = new JPanel(new GridBagLayout());
        envoltura.setOpaque(false);
        envoltura.add(derecha);
        fila.add(envoltura, BorderLayout.EAST);
        return fila;
    }

    private BotonRedondeado boton(String texto, Runnable accion) {
        BotonRedondeado b = new BotonRedondeado(texto, 9).secundario().conRelleno(0, 0);
        b.setPreferredSize(new Dimension(32, 32));
        b.setFont(Tema.sans(Font.BOLD, 16f));
        b.addActionListener(e -> accion.run());
        return b;
    }

    // ------------------------------------------------------------ resumen
    private JPanel construirResumen(Carrito carrito) {
        ResumenPrecio r;
        try {
            r = carritoController.calcularResumen(cupon);
        } catch (NegocioException ex) {
            cupon = "";
            r = carritoController.calcularResumen("");
            ventana.mostrarError(ex);
        }

        PanelRedondeado p = new PanelRedondeado(16, Tema.ROSA_PALIDO, Tema.BORDE, new BorderLayout());
        p.setPreferredSize(new Dimension(350, 340));
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.add(izq(Ui.etiqueta("Resumen del pedido", Tema.sans(Font.BOLD, 18f), Tema.TEXTO)));
        col.add(Ui.espacioV(18));

        CampoTexto campoCupon = new CampoTexto("Código de cupón", null, 10);
        campoCupon.setText(cupon);
        BotonRedondeado aplicar = new BotonRedondeado("Aplicar", 10).conRelleno(16, 9);
        aplicar.addActionListener(e -> {
            cupon = campoCupon.getText().trim();
            reconstruir();
        });
        JPanel filaCupon = new JPanel(new BorderLayout(8, 0));
        filaCupon.setOpaque(false);
        filaCupon.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        filaCupon.add(campoCupon, BorderLayout.CENTER);
        filaCupon.add(aplicar, BorderLayout.EAST);
        filaCupon.setAlignmentX(LEFT_ALIGNMENT);
        col.add(filaCupon);
        col.add(Ui.espacioV(20));

        col.add(linea("Subtotal", Formato.dinero(r.subtotal), false));
        if (r.descuento.signum() > 0) {
            col.add(linea(r.etiquetaDescuento, "- " + Formato.dinero(r.descuento), false));
        }
        col.add(linea("Delivery", r.envio.signum() == 0 ? "Gratis" : Formato.dinero(r.envio), false));
        col.add(Ui.espacioV(6));
        col.add(izq(Ui.etiqueta("Delivery gratis desde S/ 120.00", Tema.sans(Font.PLAIN, 11f), Tema.GRIS)));
        col.add(Ui.espacioV(14));
        col.add(linea("Total", Formato.dinero(r.total), true));
        col.add(Ui.espacioV(20));

        BotonRedondeado pagar = new BotonRedondeado("Finalizar y pagar", Iconos.crear(Iconos.Tipo.TARJETA, 18, Tema.BLANCO), 12)
                .conRelleno(20, 14);
        pagar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        pagar.setAlignmentX(LEFT_ALIGNMENT);
        pagar.addActionListener(e -> {
            if (!sesionController.haySesion() && !ventana.pedirSesion()) {
                return;
            }

            new CheckoutDialog(
                    ventana,
                    carritoController,
                    sesionController,
                    cupon
            ).setVisible(true);
        });
        col.add(pagar);
        col.add(Ui.espacioV(12));
        JLabel seguir = Ui.enlace("Seguir comprando", () -> ventana.mostrarCatalogo(null, ""));
        col.add(izq(seguir));
        p.add(col, BorderLayout.NORTH);
        return p;
    }

    private JLabel izq(JLabel l) {
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JPanel linea(String etiqueta, String valor, boolean total) {
        JPanel f = new JPanel(new BorderLayout());
        f.setOpaque(false);
        f.setAlignmentX(LEFT_ALIGNMENT);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, total ? 34 : 26));
        f.add(Ui.etiqueta(etiqueta, Tema.sans(total ? Font.BOLD : Font.PLAIN, total ? 16f : 13.5f), total ? Tema.TEXTO : Tema.GRIS),
                BorderLayout.WEST);
        f.add(Ui.etiqueta(valor, Tema.sans(Font.BOLD, total ? 22f : 13.5f), total ? Tema.ROSA : Tema.TEXTO), BorderLayout.EAST);
        return f;
    }

    @Override
    public void removeNotify() {
        carritoController.obtenerCarrito().quitarObservador(observador);
        super.removeNotify();
    }
}
