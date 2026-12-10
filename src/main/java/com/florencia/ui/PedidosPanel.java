package com.florencia.ui;

import com.florencia.modelo.DetallePedido;
import com.florencia.controlador.PedidoController;
import com.florencia.modelo.Pedido;
import com.florencia.observador.EventoPedido;
import com.florencia.observador.Observador;
import com.florencia.util.Formato;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Lista de pedidos. Con admin=false muestra "Mis pedidos" del cliente; con admin=true muestra todos y permite
 * avanzar el estado (patrón State). Se actualiza sola al recibir eventos (patrón Observer).
 */
public class PedidosPanel extends JPanel {

    private final MainFrame ventana;
    private final PedidoController pedidoController;
    private final boolean admin;
    private List<Pedido> pedidos = new ArrayList<>();
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final JTextArea detalle = new JTextArea();
    private final BotonRedondeado cancelar = new BotonRedondeado("Cancelar pedido", 10).secundario().conRelleno(18, 10);
    private final BotonRedondeado avanzar = new BotonRedondeado("Avanzar estado", 10).conRelleno(18, 10);
    private final BotonRedondeado voucher = new BotonRedondeado("Voucher PDF", Iconos.crear(Iconos.Tipo.TARJETA, 16, Tema.BLANCO), 10)
            .conRelleno(18, 10);
    private final Observador<EventoPedido> observador = ev -> SwingUtilities.invokeLater(this::cargar);

    public PedidosPanel(MainFrame ventana, PedidoController pedidoController, boolean admin) {
        this.ventana = ventana;
        this.pedidoController = pedidoController;
        this.admin = admin;
        setLayout(new BorderLayout(0, 16));
        setBackground(Tema.BLANCO);
        setBorder(BorderFactory.createEmptyBorder(admin ? 18 : 28, 30, admin ? 18 : 44, 30));

        if (!admin) {
            add(Ui.tituloSerif("Mis pedidos", 30f), BorderLayout.NORTH);
        }
        String[] columnas = admin
                ? new String[]{"N°", "Fecha", "Cliente", "Entrega", "Pago", "Total", "Estado"}
                : new String[]{"N°", "Fecha", "Entrega", "Pago", "Total", "Estado"};
        modelo = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        Ui.estilizarTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarDetalle();
            }
        });
        JScrollPane sp = new JScrollPane(tabla);
        sp.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        sp.getViewport().setBackground(Tema.BLANCO);
        sp.setPreferredSize(new Dimension(800, admin ? 250 : 230));

        detalle.setEditable(false);
        detalle.setFont(Tema.sans(Font.PLAIN, 13f));
        detalle.setBackground(Tema.ROSA_PALIDO);
        detalle.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JScrollPane spDetalle = new JScrollPane(detalle);
        spDetalle.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        spDetalle.setPreferredSize(new Dimension(800, 210));

        JPanel centro = new JPanel(new BorderLayout(0, 14));
        centro.setOpaque(false);
        centro.add(sp, BorderLayout.NORTH);
        centro.add(spDetalle, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        BotonRedondeado actualizar = new BotonRedondeado("Actualizar", 10).secundario().conRelleno(18, 10);
        actualizar.addActionListener(e -> cargar());
        cancelar.addActionListener(e -> accionEstado(false));
        avanzar.addActionListener(e -> accionEstado(true));
        voucher.addActionListener(e -> generarVoucher());
        botones.add(actualizar);
        botones.add(cancelar);
        if (admin) {
            botones.add(avanzar);
        }
        botones.add(voucher);
        add(botones, BorderLayout.SOUTH);

        pedidoController.observarPedidos(observador);
        cargar();
    }

    private Pedido seleccionado() {
        int fila = tabla.getSelectedRow();
        return fila < 0 || fila >= pedidos.size() ? null : pedidos.get(fila);
    }

    private void cargar() {
        int idSel = seleccionado() == null ? -1 : seleccionado().getId();
        try {
            pedidos = admin
                    ? pedidoController.listarTodosLosPedidos()
                    : pedidoController.listarMisPedidos();
        } catch (RuntimeException ex) {
            ventana.mostrarError(ex);
            return;
        }
        modelo.setRowCount(0);
        int filaSel = -1;
        for (int i = 0; i < pedidos.size(); i++) {
            Pedido p = pedidos.get(i);
            String pago = p.getMetodoPago() == com.florencia.modelo.MetodoPago.EFECTIVO ? "Contra entrega" : "Pagado";
            List<Object> fila = new ArrayList<>();
            fila.add(String.format("%05d", p.getId()));
            fila.add(Formato.fechaHora(p.getFecha()));
            if (admin) {
                fila.add(p.getClienteNombre());
            }
            fila.add(Formato.fecha(p.getFechaEntrega()));
            fila.add(pago);
            fila.add(Formato.dinero(p.getTotal()));
            fila.add(p.getEstado().getEtiqueta());
            modelo.addRow(fila.toArray());
            if (p.getId() == idSel) {
                filaSel = i;
            }
        }
        if (filaSel >= 0) {
            tabla.setRowSelectionInterval(filaSel, filaSel);
        } else {
            tabla.clearSelection();
            mostrarDetalle();
        }
    }

    private void mostrarDetalle() {
        Pedido p = seleccionado();
        boolean hay = p != null;
        cancelar.setEnabled(hay && p.getEstado().puedeCancelar());
        avanzar.setEnabled(hay && !p.getEstado().esFinal());
        voucher.setEnabled(hay);
        if (!hay) {
            detalle.setText(pedidos.isEmpty() ? "Todavía no hay pedidos." : "Selecciona un pedido para ver su detalle.");
            return;
        }
        try {
            pedidoController.cargarDetalle(p);
        } catch (RuntimeException ex) {
            ventana.mostrarError(ex);
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Pedido N° ").append(String.format("%05d", p.getId())).append("  ·  ").append(p.getEstado().getEtiqueta()).append("\n");
        sb.append("Recibe: ").append(p.getReceptor()).append("  (Tel. ").append(p.getTelefono()).append(")\n");
        sb.append("Dirección: ").append(p.getDireccion()).append("\n");
        sb.append("Entrega: ").append(Formato.fecha(p.getFechaEntrega())).append("   ·   Pago: ").append(p.getMetodoPago()).append("\n");
        if (p.getMensajeTarjeta() != null) {
            sb.append("Tarjeta: \"").append(p.getMensajeTarjeta()).append("\"\n");
        }
        sb.append("\nProductos:\n");
        for (DetallePedido d : p.getDetalles()) {
            sb.append("  • ").append(d.getCantidad()).append(" × ").append(d.getDescripcion()).append("  —  ")
                    .append(Formato.dinero(d.getSubtotal())).append("\n");
        }
        sb.append("\nSubtotal ").append(Formato.dinero(p.getSubtotal()));
        if (p.getDescuento().signum() > 0) {
            sb.append("   ·   Descuento -").append(Formato.dinero(p.getDescuento()));
        }
        sb.append("   ·   Delivery ").append(p.getEnvio().signum() == 0 ? "Gratis" : Formato.dinero(p.getEnvio()));
        sb.append("   ·   TOTAL ").append(Formato.dinero(p.getTotal()));
        detalle.setText(sb.toString());
        detalle.setCaretPosition(0);
    }

    private void accionEstado(boolean avanzarEstado) {
        Pedido p = seleccionado();
        if (p == null) {
            return;
        }
        try {
            if (avanzarEstado) {
                pedidoController.avanzarPedido(p);          // STATE: el propio estado decide si puede avanzar
            } else {
                int ok = JOptionPane.showConfirmDialog(this, "¿Seguro que quieres cancelar el pedido N° "
                        + String.format("%05d", p.getId()) + "?", "Cancelar pedido", JOptionPane.YES_NO_OPTION);
                if (ok != JOptionPane.YES_OPTION) {
                    return;
                }
               pedidoController.cancelarPedido(p);
            }
        } catch (RuntimeException ex) {
            ventana.mostrarError(ex);
        }
    }

    private void generarVoucher() {
        Pedido p = seleccionado();
        if (p == null) {
            return;
        }
        try {
            pedidoController.cargarDetalle(p);
            File pdf = Vouchers.generar(p);
            if (!Vouchers.abrir(pdf)) {
                JOptionPane.showMessageDialog(this, "Voucher guardado en:\n" + pdf.getAbsolutePath());
            }
        } catch (IOException | RuntimeException ex) {
            ventana.mostrarError(ex);
        }
    }

    @Override
    public void removeNotify() {
        pedidoController.dejarDeObservarPedidos(observador);
        super.removeNotify();
    }
}
