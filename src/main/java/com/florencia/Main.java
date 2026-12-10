package com.florencia;

import com.florencia.config.DatabaseConnection;
import com.florencia.dao.FabricaRepositoriosMySQL;
import com.florencia.modelo.Carrito;
import com.florencia.observador.BitacoraObserver;
import com.florencia.observador.NotificadorObserver;
import com.florencia.observador.StockObserver;
import com.florencia.repositorio.FabricaRepositorios;
import com.florencia.repositorio.PedidoRepository;
import com.florencia.repositorio.ProductoRepository;
import com.florencia.servicio.AuthService;
import com.florencia.servicio.CalculadorPrecioPedido;
import com.florencia.servicio.CatalogoService;
import com.florencia.servicio.FavoritosService;
import com.florencia.servicio.PagoService;
import com.florencia.servicio.PedidoService;
import com.florencia.servicio.SuscripcionService;
import com.florencia.servicio.ValidadorEntrega;
import com.florencia.fachada.FloreriaFacade;
import com.florencia.controlador.CarritoController;
import com.florencia.controlador.CatalogoController;
import com.florencia.controlador.PedidoController;
import com.florencia.controlador.ProductoController;
import com.florencia.controlador.SesionController;
import com.florencia.controlador.UsuarioController;
import com.florencia.ui.MainFrame;
import com.florencia.ui.Tema;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Punto de entrada: prueba la conexión a MySQL, arma la fachada y abre la ventana principal. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Tema.aplicarGlobal();
            try {
                DatabaseConnection.getInstancia().probar();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                        "No se pudo conectar a MySQL.\n\n"
                        + "1) Verifica que MySQL esté encendido.\n"
                        + "2) Ejecuta el script database/florencia_db.sql.\n"
                        + "3) Revisa usuario y clave en src/main/resources/config.properties.\n\n"
                        + "Detalle: " + e.getMessage(),
                        "Florencia – Error de conexión", JOptionPane.ERROR_MESSAGE);
                return;
            }
            FloreriaFacade fachada = crearFachada(new FabricaRepositoriosMySQL());

            // Punto de composición: aquí se crean las dependencias de la aplicación.
            CarritoController carritoController = new CarritoController(fachada);
            CatalogoController catalogoController = new CatalogoController(fachada);
            PedidoController pedidoController = new PedidoController(fachada);
            SesionController sesionController = new SesionController(fachada);
            ProductoController productoController = new ProductoController(fachada);
            UsuarioController usuarioController = new UsuarioController(fachada);

            new MainFrame(carritoController, catalogoController, pedidoController,
                    sesionController, productoController, usuarioController).setVisible(true);
        });
    }

    /**
     * Punto de composición de los servicios: crea cada dependencia y la entrega a la fachada.
     * Es público para poder armar el sistema con repositorios en memoria en las pruebas.
     */
    public static FloreriaFacade crearFachada(FabricaRepositorios fabrica) {
        ProductoRepository productos = fabrica.productos();
        PedidoRepository repoPedidos = fabrica.pedidos();

        PedidoService pedidos = new PedidoService(repoPedidos, productos,
                new CalculadorPrecioPedido(repoPedidos, fabrica.cupones()), new ValidadorEntrega());
        pedidos.agregarObservador(new StockObserver(productos));
        pedidos.agregarObservador(new BitacoraObserver(repoPedidos));
        pedidos.agregarObservador(new NotificadorObserver());

        return new FloreriaFacade(new Carrito(),
                new CatalogoService(fabrica.categorias(), productos),
                new AuthService(fabrica.usuarios()),
                pedidos,
                new PagoService(),
                new FavoritosService(fabrica.favoritos()),
                new SuscripcionService(fabrica.suscriptores()));
    }
}
