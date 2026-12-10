package com.florencia.ui;

import com.florencia.controlador.CarritoController;
import com.florencia.controlador.CatalogoController;
import com.florencia.controlador.PedidoController;
import com.florencia.controlador.ProductoController;
import com.florencia.controlador.UsuarioController;
import com.florencia.modelo.Categoria;
import com.florencia.controlador.SesionController;
import com.florencia.modelo.Producto;
import com.florencia.observador.EventoPedido;
import com.florencia.util.NegocioException;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 * Ventana principal, construida a mano (sin diseñador visual): cabecera fija arriba y,
 * debajo, una página con scroll que se reemplaza al navegar. Coordina los controladores
 * y actúa como punto de composición de las vistas principales.
 */
public class MainFrame extends JFrame {

    private final CarritoController carritoController;
    private final CatalogoController catalogoController;
    private final PedidoController pedidoController;
    private final SesionController sesionController;
    private final ProductoController productoController;
    private final UsuarioController usuarioController;
    private final CabeceraPanel cabecera;
    private final JScrollPane scroll = new JScrollPane();
    private AdminFrame admin;

    public MainFrame(CarritoController carritoController,
                     CatalogoController catalogoController,
                     PedidoController pedidoController,
                     SesionController sesionController,
                     ProductoController productoController,
                     UsuarioController usuarioController) {
        super("Florencia – flores con amor");
        this.carritoController = carritoController;
        this.catalogoController = catalogoController;
        this.pedidoController = pedidoController;
        this.sesionController = sesionController;
        this.productoController = productoController;
        this.usuarioController = usuarioController;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1280, 860);
        setMinimumSize(new Dimension(1050, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Tema.BLANCO);
        setLayout(new BorderLayout());

        cabecera = new CabeceraPanel(this, catalogoController, sesionController, carritoController);
        add(cabecera, BorderLayout.NORTH);

        scroll.setBorder(null);
        scroll.getViewport().setBackground(Tema.BLANCO);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);

        // OBSERVER: aviso flotante cuando cambia el estado de un pedido
        pedidoController.observarPedidos(ev -> {
            if (ev.getTipo() == EventoPedido.Tipo.ESTADO_CAMBIADO) {
                Aviso.mostrar(this, "Pedido #" + ev.getPedido().getId() + " ahora está: "
                        + ev.getPedido().getEstado().getEtiqueta());
            }
        });
        mostrarInicio();
    }

    // ------------------------------------------------------------ navegación
    private void mostrar(JComponent contenido) {
        PanelScroll pagina = new PanelScroll();
        pagina.setLayout(new BorderLayout());
        pagina.setBackground(Tema.BLANCO);
        pagina.add(contenido, BorderLayout.CENTER);
        pagina.add(new PiePagina(), BorderLayout.SOUTH);
        scroll.setViewportView(pagina);
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(0));
    }

    public void mostrarInicio() {
        cabecera.limpiarBusqueda();
        mostrar(new HomePanel(this, catalogoController, carritoController, sesionController));
    }

    
public void mostrarCatalogo(Categoria categoria, String busqueda) {

    String texto = busqueda == null ? "" : busqueda.trim();

    List<Producto> lista;
    String titulo;

    if (!texto.isEmpty()) {

        lista = catalogoController.buscarProductos(texto);
        titulo = "Resultados para «" + texto + "»";

    } else if (categoria != null) {

        lista = catalogoController.filtrarPorCategoria(categoria.getId());
        titulo = categoria.getNombre();

    } else {

        lista = catalogoController.listarProductos();
        titulo = "Todos los productos";
    }

    mostrar(new CatalogoPanel(
            this,
            catalogoController,
            carritoController,
            sesionController,
            titulo,
            lista,
            categoria,
            categoria != null || texto.isEmpty()
    ));
}

    public void mostrarFavoritos() {
        if (!sesionController.haySesion() && !pedirSesion()) {
            return;
        }
        mostrar(new CatalogoPanel(this, catalogoController, carritoController, sesionController,
                "Mis favoritos", catalogoController.listarFavoritos(), null, false));
    }

    public void mostrarCarrito() {
        mostrar(new CarritoPanel(this, carritoController, sesionController));
    }

    public void mostrarPedidos() {
        if (!sesionController.haySesion() && !pedirSesion()) {
            return;
        }

        mostrar(new PedidosPanel(this, pedidoController, false));
    }

    public void abrirProducto(Producto p) {
        new ProductoDialog(this, carritoController, p).setVisible(true);
    }

    public void abrirAdmin() {
        if (admin == null || !admin.isDisplayable()) {
            admin = new AdminFrame(this, sesionController.usuarioActual().getNombre(),
                    pedidoController, productoController, usuarioController);
        }
        admin.setVisible(true);
        admin.toFront();
    }

    // ------------------------------------------------------------ sesión
    /** Abre el formulario de acceso/registro. @return true si hay sesión iniciada. */
    public boolean pedirSesion() {
        new LoginDialog(this, sesionController).setVisible(true);
        cabecera.refrescarCuenta();
        return sesionController.haySesion();
    }

    public void cerrarSesion() {
        sesionController.cerrarSesion();

        cabecera.refrescarCuenta();

        if (admin != null) {
            admin.dispose();
        }

        mostrarInicio();
        Aviso.mostrar(this, "Sesión cerrada");
    }
    
    public void mostrarError(Throwable e) {
        boolean negocio = e instanceof NegocioException || e instanceof SecurityException;
        JOptionPane.showMessageDialog(this, e.getMessage() == null ? e.toString() : e.getMessage(),
                negocio ? "Florencia" : "Error del sistema",
                negocio ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }
}
