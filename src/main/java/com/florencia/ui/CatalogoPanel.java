package com.florencia.ui;

import com.florencia.controlador.CarritoController;
import com.florencia.controlador.CatalogoController;
import com.florencia.controlador.SesionController;
import com.florencia.modelo.Categoria;
import com.florencia.modelo.Producto;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Lista de productos en cuadrícula, con filtros por categoría (chips rosados). */
public class CatalogoPanel extends JPanel {

    public CatalogoPanel(MainFrame ventana, CatalogoController catalogoController,
                         CarritoController carritoController, SesionController sesionController,
                         String titulo, List<Producto> productos, Categoria seleccionada, boolean mostrarFiltros) {
        setLayout(new BorderLayout(0, 20));
        setBackground(Tema.BLANCO);
        setBorder(BorderFactory.createEmptyBorder(28, 40, 40, 40));

        JPanel cabecera = new JPanel();
        cabecera.setOpaque(false);
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
        JLabel t = Ui.tituloSerif(titulo, 30f);
        t.setAlignmentX(LEFT_ALIGNMENT);
        cabecera.add(t);
        JLabel n = Ui.etiqueta(productos.size() + (productos.size() == 1 ? " producto" : " productos"),
                Tema.sans(Font.PLAIN, 13f), Tema.GRIS);
        n.setAlignmentX(LEFT_ALIGNMENT);
        cabecera.add(Ui.espacioV(4));
        cabecera.add(n);

        if (mostrarFiltros) {
            cabecera.add(Ui.espacioV(16));
            JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            chips.setOpaque(false);
            chips.setAlignmentX(LEFT_ALIGNMENT);
            chips.add(chip("Todos", seleccionada == null, () -> ventana.mostrarCatalogo(null, "")));
            for (Categoria c : catalogoController.listarCategorias()) {
                boolean activa = seleccionada != null && seleccionada.getId() == c.getId();
                chips.add(chip(c.getNombre(), activa, () -> ventana.mostrarCatalogo(c, "")));
            }
            cabecera.add(chips);
        }
        add(cabecera, BorderLayout.NORTH);

        if (productos.isEmpty()) {
            JPanel vacio = new JPanel(new java.awt.GridBagLayout());
            vacio.setOpaque(false);
            vacio.setBorder(BorderFactory.createEmptyBorder(60, 0, 60, 0));
            vacio.add(Ui.etiqueta("No encontramos productos por aquí todavía.", Tema.sans(Font.PLAIN, 15f), Tema.GRIS));
            add(vacio, BorderLayout.CENTER);
            return;
        }
        JPanel cuadricula = new JPanel(new GridLayout(0, 4, 18, 22));
        cuadricula.setOpaque(false);
        for (Producto p : productos) {
            cuadricula.add(new TarjetaProducto(ventana, catalogoController, carritoController, sesionController, p, mostrarFiltros ? null : ventana::mostrarFavoritos));
        }
        int resto = (4 - productos.size() % 4) % 4;
        for (int i = 0; i < resto; i++) {
            JPanel hueco = new JPanel();
            hueco.setOpaque(false);
            cuadricula.add(hueco);
        }
        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.setOpaque(false);
        envoltorio.add(cuadricula, BorderLayout.NORTH);
        add(envoltorio, BorderLayout.CENTER);
    }

    private BotonRedondeado chip(String texto, boolean activo, Runnable accion) {
        BotonRedondeado b = new BotonRedondeado(texto, 30).conRelleno(18, 7);
        b.setFont(Tema.sans(Font.BOLD, 12.5f));
        if (!activo) {
            b.secundario();
        }
        b.addActionListener(e -> accion.run());
        return b;
    }
}
