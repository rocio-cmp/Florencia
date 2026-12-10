package com.florencia.ui;

import com.florencia.modelo.ResumenPrecio;
import com.florencia.modelo.DatosEntrega;
import com.florencia.modelo.MetodoPago;
import com.florencia.modelo.Pedido;
import com.florencia.controlador.CarritoController;
import com.florencia.controlador.SesionController;
import com.florencia.modelo.Usuario;
import com.florencia.util.Formato;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerDateModel;

/**
 * Formulario de entrega y pago (armado a mano). Al confirmar: valida el pago simulado, registra el pedido
 * (los observadores descuentan stock y guardan el historial) y genera el voucher en PDF.
 */
public class CheckoutDialog extends JDialog {

    private final MainFrame ventana;
    private final CarritoController carritoController;
    private final SesionController sesionController;
    private final String cupon;

    private final CampoTexto receptor = new CampoTexto("Nombre de quien recibe", null, 12);
    private final CampoTexto telefono = new CampoTexto("Teléfono de contacto", null, 12);
    private final CampoTexto direccion = new CampoTexto("Calle, número, distrito", null, 12);
    private final JSpinner fecha;
    private final JTextArea mensaje = new JTextArea(3, 20);
    private final JComboBox<MetodoPago> metodo = new JComboBox<>(MetodoPago.values());
    private final CampoTexto titular = new CampoTexto("Como aparece en la tarjeta", null, 12);
    private final CampoTexto numero = new CampoTexto("4111 1111 1111 1111", null, 12);
    private final CampoTexto vence = new CampoTexto("MM/AA", null, 12);
    private final CampoTexto cvv = new CampoTexto("123", null, 12);
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel panelPago = new JPanel(tarjetas);

    public CheckoutDialog(MainFrame ventana,
            CarritoController carritoController,
            SesionController sesionController,
            String cupon) {

        super(ventana, "Finalizar pedido", true);

        this.ventana = ventana;
        this.carritoController = carritoController;
        this.sesionController = sesionController;
        this.cupon = cupon;
        setSize(900, 700);
        setLocationRelativeTo(ventana);
        getContentPane().setBackground(Tema.BLANCO);
        setLayout(new BorderLayout());

        Calendar hoy = Calendar.getInstance();
        hoy.set(Calendar.HOUR_OF_DAY, 0);
        hoy.set(Calendar.MINUTE, 0);
        hoy.set(Calendar.SECOND, 0);
        hoy.set(Calendar.MILLISECOND, 0);
        Calendar manana = (Calendar) hoy.clone();
        manana.add(Calendar.DAY_OF_MONTH, 1);
        fecha = new JSpinner(new SpinnerDateModel(manana.getTime(), hoy.getTime(), null, Calendar.DAY_OF_MONTH));
        fecha.setEditor(new JSpinner.DateEditor(fecha, "dd/MM/yyyy"));

        Usuario u = sesionController.usuarioActual();
        receptor.setText(u.getNombre());
        telefono.setText(u.getTelefono() == null ? "" : u.getTelefono());

        PanelRedondeado banda = new PanelRedondeado(0, null, null, new FlowLayout(FlowLayout.LEFT, 30, 16));
        banda.conDegradado(Tema.HERO_A, Tema.HERO_B);
        banda.add(Ui.tituloSerif("Finalizar pedido", 26f));
        add(banda, BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new GridLayout(1, 2, 34, 0));
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(22, 30, 22, 30));
        cuerpo.add(columnaEntrega());
        cuerpo.add(columnaPago());
        add(cuerpo, BorderLayout.CENTER);
    }

    // ------------------------------------------------------------ columna izquierda
    private JPanel columnaEntrega() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(izq(Ui.titulo("1. Datos de entrega", 16f)));
        p.add(Ui.espacioV(12));
        p.add(Formularios.campo("¿Quién recibe?", receptor));
        p.add(Ui.espacioV(10));
        p.add(Formularios.campo("Teléfono", telefono));
        p.add(Ui.espacioV(10));
        p.add(Formularios.campo("Dirección de entrega", direccion));
        p.add(Ui.espacioV(10));
        fecha.setPreferredSize(new Dimension(160, 38));
        JPanel filaFecha = Formularios.campo("Fecha de entrega", fecha);
        filaFecha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        p.add(filaFecha);
        p.add(Ui.espacioV(10));
        mensaje.setLineWrap(true);
        mensaje.setWrapStyleWord(true);
        mensaje.setFont(Tema.sans(Font.PLAIN, 13f));
        JScrollPane sp = new JScrollPane(mensaje);
        sp.setBorder(BorderFactory.createLineBorder(new java.awt.Color(0xDDD2D5)));
        sp.setPreferredSize(new Dimension(200, 80));
        p.add(Formularios.campo("Mensaje para la tarjeta (opcional)", sp));
        return p;
    }

    // ------------------------------------------------------------ columna derecha
    private JPanel columnaPago() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(izq(Ui.titulo("2. Pago", 16f)));
        p.add(Ui.espacioV(12));
        metodo.setFont(Tema.sans(Font.PLAIN, 13f));
        p.add(Formularios.campo("Método de pago", metodo));
        p.add(Ui.espacioV(10));

        JPanel tarjeta = new JPanel();
        tarjeta.setOpaque(false);
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.add(Formularios.campo("Titular", titular));
        tarjeta.add(Ui.espacioV(8));
        tarjeta.add(Formularios.campo("Número de tarjeta", numero));
        tarjeta.add(Ui.espacioV(8));
        JPanel fila = new JPanel(new GridLayout(1, 2, 12, 0));
        fila.setOpaque(false);
        fila.setAlignmentX(LEFT_ALIGNMENT);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        fila.add(Formularios.campo("Vence", vence));
        fila.add(Formularios.campo("CVV", cvv));
        tarjeta.add(fila);
        panelPago.setOpaque(false);
        panelPago.setAlignmentX(LEFT_ALIGNMENT);
        panelPago.add(tarjeta, "TARJETA");
        JPanel otro = new JPanel(new BorderLayout());
        otro.setOpaque(false);
        JLabel nota = Ui.etiqueta("<html>El pago con este método se coordina al confirmar el pedido.<br>No necesitas ingresar datos de tarjeta.</html>",
                Tema.sans(Font.PLAIN, 12.5f), Tema.GRIS);
        otro.add(nota, BorderLayout.NORTH);
        panelPago.add(otro, "OTRO");
        panelPago.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));
        panelPago.setPreferredSize(new Dimension(300, 230));
        metodo.addActionListener(e -> tarjetas.show(panelPago, metodo.getSelectedItem() == MetodoPago.TARJETA ? "TARJETA" : "OTRO"));
        p.add(panelPago);
        p.add(Ui.espacioV(10));

        ResumenPrecio r = carritoController.calcularResumen(cupon);
        PanelRedondeado total = new PanelRedondeado(14, Tema.ROSA_PALIDO, Tema.BORDE, new BorderLayout());
        total.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        total.setAlignmentX(LEFT_ALIGNMENT);
        total.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        total.add(Ui.etiqueta("Total a pagar", Tema.sans(Font.BOLD, 14f), Tema.TEXTO), BorderLayout.WEST);
        total.add(Ui.etiqueta(Formato.dinero(r.total), Tema.sans(Font.BOLD, 20f), Tema.ROSA), BorderLayout.EAST);
        p.add(total);
        p.add(Ui.espacioV(12));

        BotonRedondeado pagar = new BotonRedondeado("Confirmar y pagar", Iconos.crear(Iconos.Tipo.ESCUDO, 18, Tema.BLANCO), 12)
                .conRelleno(20, 14);
        pagar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        pagar.setAlignmentX(LEFT_ALIGNMENT);
        pagar.addActionListener(e -> confirmar());
        p.add(pagar);
        return p;
    }

    private JLabel izq(JLabel l) {
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    // ------------------------------------------------------------ confirmar
    private void confirmar() {
        try {
            DatosEntrega d = new DatosEntrega();
            d.receptor = receptor.getText();
            d.telefono = telefono.getText();
            d.direccion = direccion.getText();
            d.fechaEntrega = ((Date) fecha.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            d.mensajeTarjeta = mensaje.getText();
            d.metodoPago = (MetodoPago) metodo.getSelectedItem();

            Pedido pedido = carritoController.pagarYConfirmar(
                    d,
                    cupon,
                    numero.getText(),
                    vence.getText(),
                    cvv.getText(),
                    titular.getText()
            );
            dispose();
            mostrarExito(pedido);
        } catch (RuntimeException ex) {
            ventana.mostrarError(ex);
        }
    }

    private void mostrarExito(Pedido pedido) {
        File pdf = null;
        String detalle;
        try {
            pdf = Vouchers.generar(pedido);
            detalle = "Tu voucher en PDF se guardó en:\n" + pdf.getAbsolutePath();
        } catch (java.io.IOException ex) {
            detalle = "El pedido se registró, pero no se pudo crear el voucher: " + ex.getMessage();
        }
        String mensajeFinal = "¡Gracias por tu compra!\n\nPedido N° " + String.format("%05d", pedido.getId())
                + "  ·  Total " + Formato.dinero(pedido.getTotal()) + "\n\n" + detalle;
        Object[] opciones = pdf == null ? new Object[]{"Ver mis pedidos"} : new Object[]{"Abrir voucher", "Ver mis pedidos"};
        int r = JOptionPane.showOptionDialog(ventana, mensajeFinal, "Pedido confirmado", JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE, null, opciones, opciones[0]);
        if (pdf != null && r == 0) {
            if (!Vouchers.abrir(pdf)) {
                JOptionPane.showMessageDialog(ventana, "No se pudo abrir el visor de PDF.\nEl archivo está en:\n" + pdf.getAbsolutePath());
            }
            ventana.mostrarPedidos();
        } else if (r >= 0) {
            ventana.mostrarPedidos();
        } else {
            ventana.mostrarInicio();
        }
    }
}
