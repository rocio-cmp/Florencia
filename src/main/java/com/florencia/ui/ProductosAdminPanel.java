package com.florencia.ui;

import com.florencia.controlador.ProductoController;
import com.florencia.modelo.Categoria;
import com.florencia.modelo.DatosProducto;
import com.florencia.modelo.Paleta;
import com.florencia.modelo.Producto;
import com.florencia.modelo.TipoProducto;
import com.florencia.util.Formato;
import com.florencia.util.NegocioException;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Administración del catálogo: crear, editar y desactivar productos. Usa la fábrica y el proxy de protección. */
public class ProductosAdminPanel extends JPanel {

    private final MainFrame ventana;
    private final ProductoController productoController;
    private List<Producto> productos = new ArrayList<>();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Nombre", "Tipo", "Precio", "Stock", "Popular", "Activo"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabla = new JTable(modelo);

    private int idActual = 0;
    private final CampoTexto nombre = new CampoTexto("Nombre del producto", null, 10);
    private final CampoTexto descripcion = new CampoTexto("Descripción corta", null, 10);
    private final CampoTexto precio = new CampoTexto("0.00", null, 10);
    private final CampoTexto stock = new CampoTexto("0", null, 10);
    private final JComboBox<TipoProducto> tipo = new JComboBox<>(TipoProducto.values());
    private final JComboBox<Categoria> categoria = new JComboBox<>();
    private final JComboBox<Paleta> paleta = new JComboBox<>(Paleta.values());
    private final JCheckBox popular = new JCheckBox("Mostrar en populares");
    private final JCheckBox activo = new JCheckBox("Activo en la tienda");

    public ProductosAdminPanel(MainFrame ventana, ProductoController productoController) {
        this.ventana = ventana;
        this.productoController = productoController;
        setLayout(new BorderLayout(20, 0));
        setBackground(Tema.BLANCO);
        setBorder(BorderFactory.createEmptyBorder(18, 30, 18, 30));

        for (Categoria c : productoController.listarCategorias()) {
            categoria.addItem(c);
        }
        Ui.estilizarTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarEnFormulario();
            }
        });
        JScrollPane sp = new JScrollPane(tabla);
        sp.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        sp.getViewport().setBackground(Tema.BLANCO);
        add(sp, BorderLayout.CENTER);
        add(construirFormulario(), BorderLayout.EAST);
        cargar();
    }

    private JPanel construirFormulario() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(340, 500));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(Ui.titulo("Producto", 17f));
        p.add(Ui.espacioV(10));
        p.add(Formularios.campo("Nombre", nombre));
        p.add(Ui.espacioV(6));
        p.add(Formularios.campo("Descripción", descripcion));
        p.add(Ui.espacioV(6));
        JPanel fila = new JPanel(new java.awt.GridLayout(1, 2, 10, 0));
        fila.setOpaque(false);
        fila.setAlignmentX(LEFT_ALIGNMENT);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        fila.add(Formularios.campo("Precio (S/)", precio));
        fila.add(Formularios.campo("Stock", stock));
        p.add(fila);
        p.add(Ui.espacioV(6));
        p.add(Formularios.campo("Tipo", tipo));
        p.add(Ui.espacioV(6));
        p.add(Formularios.campo("Categoría", categoria));
        p.add(Ui.espacioV(6));
        p.add(Formularios.campo("Colores de la ilustración", paleta));
        p.add(Ui.espacioV(6));
        popular.setOpaque(false);
        activo.setOpaque(false);
        popular.setAlignmentX(LEFT_ALIGNMENT);
        activo.setAlignmentX(LEFT_ALIGNMENT);
        p.add(popular);
        p.add(activo);
        p.add(Ui.espacioV(12));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.setOpaque(false);
        botones.setAlignmentX(LEFT_ALIGNMENT);
        BotonRedondeado nuevo = new BotonRedondeado("Nuevo", 10).secundario().conRelleno(16, 9);
        BotonRedondeado guardar = new BotonRedondeado("Guardar", 10).conRelleno(18, 9);
        BotonRedondeado quitar = new BotonRedondeado("Desactivar", 10).secundario().conRelleno(16, 9);
        nuevo.addActionListener(e -> limpiar());
        guardar.addActionListener(e -> guardar());
        quitar.addActionListener(e -> desactivar());
        botones.add(nuevo);
        botones.add(guardar);
        botones.add(quitar);
        p.add(botones);
        limpiar();
        return p;
    }

    private void cargar() {
        try {
            productos = productoController.listarProductosAdministrables();
        } catch (RuntimeException ex) {
            ventana.mostrarError(ex);
            return;
        }
        modelo.setRowCount(0);
        for (Producto p : productos) {
            modelo.addRow(new Object[]{p.getId(), p.getNombre(), p.getTipo().getEtiqueta(), Formato.dinero(p.getPrecio()),
                p.getStock(), p.isPopular() ? "Sí" : "No", p.isActivo() ? "Sí" : "No"});
        }
    }

    private void cargarEnFormulario() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= productos.size()) {
            return;
        }
        Producto p = productos.get(fila);
        idActual = p.getId();
        nombre.setText(p.getNombre());
        descripcion.setText(p.getDetalle());
        precio.setText(p.getPrecio().toPlainString());
        stock.setText(String.valueOf(p.getStock()));
        tipo.setSelectedItem(p.getTipo());
        paleta.setSelectedItem(p.getPaleta());
        for (int i = 0; i < categoria.getItemCount(); i++) {
            if (categoria.getItemAt(i).getId() == p.getCategoriaId()) {
                categoria.setSelectedIndex(i);
            }
        }
        popular.setSelected(p.isPopular());
        activo.setSelected(p.isActivo());
    }

    private void limpiar() {
        idActual = 0;
        tabla.clearSelection();
        nombre.setText("");
        descripcion.setText("");
        precio.setText("");
        stock.setText("0");
        tipo.setSelectedIndex(0);
        paleta.setSelectedIndex(0);
        if (categoria.getItemCount() > 0) {
            categoria.setSelectedIndex(0);
        }
        popular.setSelected(false);
        activo.setSelected(true);
    }

    private void guardar() {
        try {
            DatosProducto d = new DatosProducto();
            d.id = idActual;
            d.nombre = nombre.getText().trim();
            d.descripcion = descripcion.getText().trim();
            try {
                d.precio = new BigDecimal(precio.getText().trim().replace(',', '.'));
                d.stock = Integer.parseInt(stock.getText().trim());
            } catch (NumberFormatException ex) {
                throw new NegocioException("Precio y stock deben ser números válidos.");
            }
            d.tipo = (TipoProducto) tipo.getSelectedItem();
            d.paleta = (Paleta) paleta.getSelectedItem();
            d.categoriaId = ((Categoria) categoria.getSelectedItem()).getId();
            d.popular = popular.isSelected();
            d.activo = activo.isSelected();
            productoController.guardar(d);
            Aviso.mostrar(ventana, "Producto guardado");
            limpiar();
            cargar();
        } catch (RuntimeException ex) {
            ventana.mostrarError(ex);
        }
    }

    private void desactivar() {
        if (idActual == 0) {
            return;
        }
        try {
            productoController.desactivar(idActual);
            Aviso.mostrar(ventana, "Producto desactivado");
            limpiar();
            cargar();
        } catch (RuntimeException ex) {
            ventana.mostrarError(ex);
        }
    }
}
