package com.florencia.ui;

import com.florencia.decorador.ExtraTipo;
import com.florencia.decorador.Extras;
import com.florencia.controlador.CarritoController;
import com.florencia.modelo.ItemVendible;
import com.florencia.modelo.Producto;
import com.florencia.util.Formato;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;

/** Detalle de un producto: ilustración, datos y personalización con extras (patrón Decorator). */
public class ProductoDialog extends JDialog {

    private final Producto producto;
    private final Map<ExtraTipo, JCheckBox> casillas = new EnumMap<>(ExtraTipo.class);
    private final JSpinner cantidad;
    private final JLabel precioTotal = Ui.etiqueta("", Tema.sans(Font.BOLD, 26f), Tema.ROSA);

    public ProductoDialog(MainFrame ventana, CarritoController carritoController, Producto producto) {
        super(ventana, producto.getNombre(), true);
        this.producto = producto;
        setSize(900, 580);
        setLocationRelativeTo(ventana);
        getContentPane().setBackground(Tema.BLANCO);
        setLayout(new BorderLayout());

        ImagenProducto imagen = new ImagenProducto(producto.getPaleta(), producto.getTipo(), producto.getId(),
                producto.getImagen(), 400, 580, 0);
        add(imagen, BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setBackground(Tema.BLANCO);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBorder(BorderFactory.createEmptyBorder(30, 32, 26, 32));

        info.add(alinear(Ui.etiqueta(producto.getTipo().getEtiqueta().toUpperCase(), Tema.sans(Font.BOLD, 11f), Tema.ROSA)));
        info.add(Ui.espacioV(4));
        info.add(alinear(Ui.tituloSerif(producto.getNombre(), 30f)));
        info.add(Ui.espacioV(8));

        JTextArea desc = new JTextArea(producto.getDetalle());
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setEditable(false);
        desc.setOpaque(false);
        desc.setFont(Tema.sans(Font.PLAIN, 13f));
        desc.setForeground(Tema.GRIS);
        desc.setBorder(null);
        desc.setAlignmentX(LEFT_ALIGNMENT);
        desc.setMaximumSize(new Dimension(420, 70));
        info.add(desc);
        info.add(Ui.espacioV(10));

        // polimorfismo: cada tipo de producto define su empaque y su tiempo de preparación
        info.add(alinear(Ui.etiqueta("<html><b>Empaque:</b> " + producto.getEmpaque() + "<br><b>Preparación:</b> ~"
                + producto.getTiempoPreparacionMin() + " min<br><b>Disponibles:</b> " + producto.getStock() + "</html>",
                Tema.sans(Font.PLAIN, 12f), Tema.TEXTO)));
        info.add(Ui.espacioV(16));

        info.add(alinear(Ui.etiqueta("Personaliza tu regalo", Tema.sans(Font.BOLD, 14f), Tema.TEXTO)));
        info.add(Ui.espacioV(6));
        for (ExtraTipo extra : ExtraTipo.values()) {
            JCheckBox cb = new JCheckBox(extra.getNombre() + "   + " + Formato.dinero(extra.getPrecio()));
            cb.setOpaque(false);
            cb.setFont(Tema.sans(Font.PLAIN, 13f));
            cb.setFocusPainted(false);
            cb.setAlignmentX(LEFT_ALIGNMENT);
            cb.addActionListener(e -> actualizarPrecio());
            casillas.put(extra, cb);
            info.add(cb);
        }
        info.add(Ui.espacioV(14));

        int maximo = Math.max(1, producto.getStock());
        cantidad = new JSpinner(new SpinnerNumberModel(1, 1, maximo, 1));
        cantidad.setPreferredSize(new Dimension(70, 34));
        cantidad.addChangeListener(e -> actualizarPrecio());
        JPanel filaCantidad = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filaCantidad.setOpaque(false);
        filaCantidad.setAlignmentX(LEFT_ALIGNMENT);
        filaCantidad.add(Ui.etiqueta("Cantidad", Tema.sans(Font.BOLD, 13f), Tema.TEXTO));
        filaCantidad.add(cantidad);
        info.add(filaCantidad);
        info.add(Ui.espacioV(14));
        info.add(alinear(precioTotal));
        info.add(Ui.espacioV(12));

        BotonRedondeado agregar = new BotonRedondeado(producto.getStock() > 0 ? "Agregar al carrito" : "Agotado",
                Iconos.crear(Iconos.Tipo.CARRITO, 18, Tema.BLANCO), 12).conRelleno(26, 13);
        agregar.setEnabled(producto.getStock() > 0);
        agregar.setAlignmentX(LEFT_ALIGNMENT);
        agregar.addActionListener(e -> {
            try {
                carritoController.agregarProducto(
                        producto,
                        extrasElegidos(),
                        (Integer) cantidad.getValue()
                );
                dispose();
                Aviso.mostrar(ventana, "«" + producto.getNombre() + "» se agregó al carrito");
            } catch (RuntimeException ex) {
                ventana.mostrarError(ex);
            }
        });
        info.add(agregar);
        add(info, BorderLayout.CENTER);
        actualizarPrecio();
    }

    private JLabel alinear(JLabel l) {
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private List<ExtraTipo> extrasElegidos() {
        List<ExtraTipo> lista = new ArrayList<>();
        for (Map.Entry<ExtraTipo, JCheckBox> e : casillas.entrySet()) {
            if (e.getValue().isSelected()) {
                lista.add(e.getKey());
            }
        }
        return lista;
    }

    private void actualizarPrecio() {
        ItemVendible item = Extras.aplicar(producto, extrasElegidos());     // DECORATOR
        BigDecimal total = item.getPrecio().multiply(BigDecimal.valueOf((Integer) cantidad.getValue()));
        precioTotal.setText(Formato.dinero(total));
    }
}
