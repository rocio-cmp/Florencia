package com.florencia.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.florencia.Main;
import com.florencia.config.Sesion;
import com.florencia.decorador.ExtraTipo;
import com.florencia.fachada.FloreriaFacade;
import com.florencia.memoria.FabricaRepositoriosMemoria;
import com.florencia.modelo.DatosEntrega;
import com.florencia.modelo.MetodoPago;
import com.florencia.modelo.Pedido;
import com.florencia.modelo.Producto;
import com.florencia.modelo.ResumenPrecio;
import com.florencia.observador.EventoPedido;
import com.florencia.util.NegocioException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Prueba el sistema completo (fachada + servicios + patrones) con repositorios en memoria. */
class FlujoPedidoTest {

    private FloreriaFacade fachada;

    @BeforeEach
    void preparar() {
        Sesion.getInstancia().cerrar();
        fachada = Main.crearFachada(new FabricaRepositoriosMemoria());
        fachada.iniciarSesion("cliente@florencia.com", "cliente123");
    }

    @AfterEach
    void limpiar() {
        Sesion.getInstancia().cerrar();
    }

    private Producto producto(String nombre) {
        for (Producto p : fachada.productos()) {
            if (p.getNombre().equals(nombre)) {
                return p;
            }
        }
        throw new AssertionError("No existe " + nombre);
    }

    private DatosEntrega entrega() {
        DatosEntrega d = new DatosEntrega();
        d.receptor = "María Pérez";
        d.telefono = "987654321";
        d.direccion = "Av. Larco 123, Miraflores";
        d.fechaEntrega = LocalDate.now().plusDays(2);
        d.metodoPago = MetodoPago.EFECTIVO;
        return d;
    }

    // ---------------------------------------------------------------- precios
    @Test
    void envioGratisDesdeElMontoMinimo() {
        fachada.agregarAlCarrito(producto("Romance"));            // 119.90 -> paga envío (10)
        assertEquals(new BigDecimal("10.00"), fachada.calcularResumen(null).envio);

        fachada.agregarAlCarrito(producto("Ternura"));            // 209.80 -> envío gratis
        assertEquals(0, fachada.calcularResumen(null).envio.compareTo(BigDecimal.ZERO));
    }

    @Test
    void cuponAplicaElPorcentajeSobreElSubtotal() {
        fachada.agregarAlCarrito(producto("Ternura"));            // 89.90
        ResumenPrecio r = fachada.calcularResumen("flor10");
        assertEquals(new BigDecimal("8.99"), r.descuento);
    }

    @Test
    void cuponInexistenteSeRechaza() {
        fachada.agregarAlCarrito(producto("Ternura"));
        assertThrows(NegocioException.class, () -> fachada.calcularResumen("NOEXISTE"));
    }

    @Test
    void cuponDePrimerPedidoNoSirveEnElSegundo() {
        fachada.agregarAlCarrito(producto("Ternura"));
        fachada.confirmarPedido(entrega(), "FLOR10");
        fachada.agregarAlCarrito(producto("Ternura"));
        assertThrows(NegocioException.class, () -> fachada.calcularResumen("FLOR10"));
    }

    // ---------------------------------------------------------------- pedido + observer
    @Test
    void confirmarPedidoDescuentaStockYVaciaElCarrito() {
        Producto p = producto("Ternura");
        int antes = p.getStock();
        fachada.agregarAlCarrito(p, Arrays.asList(ExtraTipo.TARJETA), 2);

        Pedido pedido = fachada.confirmarPedido(entrega(), null);

        assertEquals("PENDIENTE", pedido.getEstado().getCodigo());
        assertEquals(antes - 2, p.getStock());
        assertTrue(fachada.getCarrito().estaVacio());
        assertEquals(1, fachada.misPedidos().size());
    }

    @Test
    void cancelarDevuelveElStock() {
        Producto p = producto("Romance");
        int antes = p.getStock();
        fachada.agregarAlCarrito(p, Collections.<ExtraTipo>emptyList(), 3);
        Pedido pedido = fachada.confirmarPedido(entrega(), null);
        assertEquals(antes - 3, p.getStock());

        fachada.cancelarPedido(pedido);

        assertEquals("CANCELADO", pedido.getEstado().getCodigo());
        assertEquals(antes, p.getStock());
    }

    @Test
    void noSePuedeComprarMasDelStockDisponible() {
        Producto p = producto("Bouquet novia clásico");           // stock 6
        fachada.agregarAlCarrito(p, Collections.<ExtraTipo>emptyList(), 7);
        assertThrows(NegocioException.class, () -> fachada.confirmarPedido(entrega(), null));
        assertEquals(6, p.getStock());
    }

    @Test
    void elObservadorRecibeLosEventosDelPedido() {
        List<EventoPedido.Tipo> eventos = new ArrayList<>();
        fachada.observarPedidos(e -> eventos.add(e.getTipo()));

        fachada.agregarAlCarrito(producto("Ternura"));
        Pedido pedido = fachada.confirmarPedido(entrega(), null);
        fachada.avanzarPedido(pedido);
        fachada.cancelarPedido(pedido);

        assertEquals(Arrays.asList(EventoPedido.Tipo.CREADO, EventoPedido.Tipo.ESTADO_CAMBIADO,
                EventoPedido.Tipo.CANCELADO), eventos);
    }

    @Test
    void elCarritoAvisaASusObservadores() {
        int[] avisos = {0};
        fachada.getCarrito().agregarObservador(c -> avisos[0]++);
        fachada.agregarAlCarrito(producto("Ternura"));
        fachada.getCarrito().vaciar();
        assertEquals(2, avisos[0]);
    }

    // ---------------------------------------------------------------- seguridad de operaciones
    @Test
    void unClienteNoPuedeUsarLaAdministracion() {
        assertFalse(fachada.esAdmin());
        assertThrows(NegocioException.class, () -> fachada.productosAdministrables());
        assertThrows(NegocioException.class, () -> fachada.usuariosAdministrables());
    }

    @Test
    void elAdministradorSiPuede() {
        fachada.cerrarSesion();
        fachada.iniciarSesion("admin@florencia.com", "admin123");
        assertTrue(fachada.esAdmin());
        assertFalse(fachada.productosAdministrables().isEmpty());
    }

    // ---------------------------------------------------------------- favoritos y sesión
    @Test
    void favoritosSeAlternanYSeLimpianAlCerrarSesion() {
        Producto p = producto("Ternura");
        assertTrue(fachada.alternarFavorito(p));
        assertTrue(fachada.esFavorito(p));
        assertFalse(fachada.alternarFavorito(p));

        fachada.alternarFavorito(p);
        fachada.cerrarSesion();
        assertFalse(fachada.esFavorito(p));
    }

    @Test
    void sinSesionNoSePuedeConfirmarPedido() {
        fachada.agregarAlCarrito(producto("Ternura"));
        fachada.cerrarSesion();
        assertThrows(NegocioException.class, () -> fachada.confirmarPedido(entrega(), null));
    }
}
