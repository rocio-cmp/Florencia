package com.florencia.ui;

import com.florencia.controlador.CarritoController;
import com.florencia.controlador.CatalogoController;
import com.florencia.controlador.SesionController;
import com.florencia.modelo.Producto;
import com.florencia.util.Formato;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

/** Tarjeta de producto: foto/ilustración, corazón de favoritos, nombre, precio y botón de carrito. */
public class TarjetaProducto extends PanelRedondeado {

    public TarjetaProducto(MainFrame ventana, CatalogoController catalogoController,
                           CarritoController carritoController, SesionController sesionController,
                           Producto producto, Runnable alCambiarFavorito) {
        super(14, Tema.BLANCO, Tema.BORDE, new BorderLayout());
        conSombra(true);
        setBorder(BorderFactory.createEmptyBorder(1, 1, 4, 4));

        ImagenProducto imagen = new ImagenProducto(producto.getPaleta(), producto.getTipo(), producto.getId(),
                producto.getImagen(), 200, 210, 13);
        imagen.conCorazon(catalogoController.esFavorito(producto), () -> {
            if (!sesionController.haySesion() && !ventana.pedirSesion()) {
                return;
            }
            try {
                boolean ahoraFavorito = catalogoController.alternarFavorito(producto);
                imagen.setFavorito(ahoraFavorito);
                Aviso.mostrar(ventana, ahoraFavorito ? "Guardado en favoritos" : "Quitado de favoritos");
                if (alCambiarFavorito != null) {
                    alCambiarFavorito.run();
                }
            } catch (RuntimeException ex) {
                ventana.mostrarError(ex);
            }
        });
        imagen.alHacerClick(() -> ventana.abrirProducto(producto));
        add(imagen, BorderLayout.CENTER);

        JPanel info = new JPanel(new BorderLayout());
        info.setOpaque(false);
        info.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 12));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(Ui.etiqueta(producto.getNombre(), Tema.sans(Font.BOLD, 13.5f), Tema.TEXTO));
        textos.add(Ui.espacioV(10));
        textos.add(Ui.etiqueta(Formato.dinero(producto.getPrecio()), Tema.sans(Font.BOLD, 15f), Tema.TEXTO));
        info.add(textos, BorderLayout.CENTER);

        BotonRedondeado carrito = new BotonRedondeado("", Iconos.crear(Iconos.Tipo.CARRITO, 18, Tema.BLANCO), 9)
                .conRelleno(9, 9);
        carrito.setPreferredSize(new Dimension(38, 38));
        carrito.addActionListener(e -> {
            try {
                carritoController.agregarProducto(producto);
                Aviso.mostrar(ventana, "«" + producto.getNombre() + "» se agregó al carrito");
            } catch (RuntimeException ex) {
                ventana.mostrarError(ex);
            }
        });
        JPanel abajo = new JPanel(new BorderLayout());
        abajo.setOpaque(false);
        abajo.add(carrito, BorderLayout.SOUTH);
        info.add(abajo, BorderLayout.EAST);
        add(info, BorderLayout.SOUTH);
    }
}
