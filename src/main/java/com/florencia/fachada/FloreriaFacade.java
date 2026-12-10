package com.florencia.fachada;

import com.florencia.config.Sesion;
import com.florencia.decorador.ExtraTipo;
import com.florencia.decorador.Extras;
import com.florencia.modelo.ResumenPrecio;
import com.florencia.modelo.Carrito;
import com.florencia.modelo.Categoria;
import com.florencia.modelo.DatosEntrega;
import com.florencia.modelo.DatosProducto;
import com.florencia.modelo.ItemVendible;
import com.florencia.modelo.MetodoPago;
import com.florencia.modelo.Pedido;
import com.florencia.modelo.Producto;
import com.florencia.modelo.Rol;
import com.florencia.modelo.Usuario;
import com.florencia.observador.EventoPedido;
import com.florencia.observador.Observador;
import com.florencia.puerto.CarritoOperations;
import com.florencia.puerto.CatalogoOperations;
import com.florencia.puerto.PedidoOperations;
import com.florencia.puerto.SesionOperations;
import com.florencia.puerto.ProductoAdminOperations;
import com.florencia.puerto.UsuarioAdminOperations;
import com.florencia.servicio.AuthService;
import com.florencia.servicio.CatalogoService;
import com.florencia.servicio.FavoritosService;
import com.florencia.servicio.PagoService;
import com.florencia.servicio.PedidoService;
import com.florencia.servicio.SuscripcionService;
import com.florencia.util.NegocioException;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Patrón FACADE (estructural).
 * La interfaz gráfica solo habla con esta clase: ella coordina catálogo, sesión, carrito,
 * pedidos, favoritos y suscripciones.
 * La ventana no conoce ningún DAO ni ninguna regla de negocio (bajo acoplamiento).
 */
public class FloreriaFacade implements CarritoOperations, CatalogoOperations, PedidoOperations,
        SesionOperations, ProductoAdminOperations, UsuarioAdminOperations {

    private final Carrito carrito;
    private final CatalogoService catalogo;
    private final AuthService auth;
    private final PedidoService pedidos;
    private final PagoService pagos;
    private final FavoritosService favoritos;
    private final SuscripcionService suscripciones;

    /** Todas las dependencias llegan por constructor; quien arma la aplicación (Main) las crea. */
    public FloreriaFacade(Carrito carrito, CatalogoService catalogo, AuthService auth, PedidoService pedidos,
                          PagoService pagos, FavoritosService favoritos, SuscripcionService suscripciones) {
        this.carrito = carrito;
        this.catalogo = catalogo;
        this.auth = auth;
        this.pedidos = pedidos;
        this.pagos = pagos;
        this.favoritos = favoritos;
        this.suscripciones = suscripciones;
    }

    // ------------------------------------------------------------ catálogo
    public List<Categoria> categorias() { return catalogo.categorias(); }
    public List<Producto> populares(int n) { return catalogo.populares(n); }
    public List<Producto> productos() { return catalogo.todos(); }
    public List<Producto> productosPorCategoria(int categoriaId) { return catalogo.porCategoria(categoriaId); }
    public List<Producto> buscar(String texto) { return catalogo.buscar(texto); }

    public List<Producto> favoritosDelUsuario() {
        List<Producto> todos = catalogo.todos();
        todos.removeIf(p -> !favoritos.esFavorito(p.getId()));
        return todos;
    }

    // ------------------------------------------------------------ sesión
    public Usuario iniciarSesion(String email, String clave) {
        Usuario u = auth.iniciarSesion(email, clave);
        favoritos.cargar(u.getId());
        return u;
    }

    public Usuario registrar(String nombre, String email, String telefono, String clave) {
        Usuario u = auth.registrar(nombre, email, telefono, clave);
        favoritos.limpiar();
        return u;
    }

    public void cerrarSesion() {
        auth.cerrarSesion();
        favoritos.limpiar();
    }

    public Usuario usuarioActual() { return Sesion.getInstancia().getUsuario(); }
    public boolean haySesion() { return Sesion.getInstancia().haySesion(); }
    public boolean esAdmin() { return Sesion.getInstancia().esAdmin(); }

    // ------------------------------------------------------------ carrito
    public Carrito getCarrito() { return carrito; }

    /** Aplica los extras elegidos con el patrón Decorator y agrega la línea al carrito. */
    public void agregarAlCarrito(Producto producto, Collection<ExtraTipo> extras, int cantidad) {
        if (producto.getStock() <= 0) {
            throw new NegocioException("'" + producto.getNombre() + "' está agotado por el momento.");
        }
        ItemVendible item = Extras.aplicar(producto, extras);
        carrito.agregar(item, cantidad);
    }

    public void agregarAlCarrito(Producto producto) {
        agregarAlCarrito(producto, Collections.<ExtraTipo>emptyList(), 1);
    }

    public ResumenPrecio calcularResumen(String cupon) {
        return pedidos.calcular(carrito, usuarioActual(), cupon);
    }

    /** Valida el pago (simulado) y, si se aprueba, registra el pedido. */
    public Pedido pagarYConfirmar(DatosEntrega datos, String cupon, String numeroTarjeta, String vencimiento,
                                  String cvv, String titular) {
        pagos.procesar(datos.metodoPago, numeroTarjeta, vencimiento, cvv, titular);
        return confirmarPedido(datos, cupon);
    }

    public Pedido confirmarPedido(DatosEntrega datos, String cupon) {
        Pedido pedido = pedidos.confirmar(carrito, usuarioActual(), datos, cupon);
        carrito.vaciar();
        return pedido;
    }

    // ------------------------------------------------------------ pedidos
    public List<Pedido> misPedidos() { return pedidos.pedidosDe(usuarioActual()); }
    public List<Pedido> todosLosPedidos() { return pedidos.todos(); }
    public void cargarDetalle(Pedido p) { pedidos.cargarDetalle(p); }
    public void avanzarPedido(Pedido p) { pedidos.avanzar(p); }
    public void cancelarPedido(Pedido p) { pedidos.cancelar(p); }

    public void observarPedidos(Observador<EventoPedido> o) { pedidos.agregarObservador(o); }
    public void dejarDeObservarPedidos(Observador<EventoPedido> o) { pedidos.quitarObservador(o); }

    // ------------------------------------------------------------ favoritos y suscripción
    public boolean esFavorito(Producto p) { return favoritos.esFavorito(p.getId()); }

    /** @return true si quedó como favorito, false si se quitó. */
    public boolean alternarFavorito(Producto p) {
        if (!haySesion()) {
            throw new NegocioException("Inicia sesión para guardar tus favoritos.");
        }
        return favoritos.alternar(usuarioActual().getId(), p.getId());
    }

    public boolean suscribir(String email) {
        return suscripciones.suscribir(email);
    }

    // ------------------------------------------------------------ administración
    public List<Producto> productosAdministrables() {
        exigirAdministrador();
        return catalogo.administrables();
    }
    public Producto guardarProducto(DatosProducto datos) {
        exigirAdministrador();
        return catalogo.guardar(datos);
    }
    public void eliminarProducto(int id) {
        exigirAdministrador();
        catalogo.eliminar(id);
    }
    public List<Usuario> usuariosAdministrables() {
        exigirAdministrador();
        return auth.listar();
    }
    public Usuario crearUsuarioAdmin(String nombre, String email, String telefono, String clave, Rol rol) {
        exigirAdministrador();
        return auth.crearPorAdmin(nombre, email, telefono, clave, rol);
    }
    public void cambiarRolUsuario(Usuario u, Rol rol) {
        exigirAdministrador();
        auth.cambiarRol(u, rol);
    }
    private void exigirAdministrador() {
        if (!esAdmin()) throw new NegocioException("Solo un administrador puede realizar esta operación.");
    }
}
