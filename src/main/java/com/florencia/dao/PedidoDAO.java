package com.florencia.dao;

import com.florencia.estado.EstadoPedidoFactory;
import com.florencia.modelo.DetallePedido;
import com.florencia.modelo.MetodoPago;
import com.florencia.modelo.Pedido;
import com.florencia.repositorio.PedidoRepository;
import com.florencia.util.RepositorioException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO implements PedidoRepository {

    /** Se lanza dentro de la transacción para forzar el rollback si el stock ya no alcanza. */
    private static final class StockInsuficienteException extends SQLException {
        StockInsuficienteException(String mensaje) {
            super(mensaje);
        }
    }

    private static final String SELECT =
            "SELECT p.id, p.usuario_id, u.nombre AS cliente, p.cupon_id, c.codigo AS cupon, p.fecha_pedido, "
            + "p.fecha_entrega, p.estado, p.receptor, p.telefono_contacto, p.direccion_entrega, "
            + "p.mensaje_tarjeta, p.metodo_pago, p.subtotal, p.descuento, p.envio, p.total "
            + "FROM pedido p JOIN usuario u ON u.id = p.usuario_id "
            + "LEFT JOIN cupon c ON c.id = p.cupon_id ";

    private Pedido mapear(ResultSet rs) throws SQLException {
        Pedido p = new Pedido();
        p.setId(rs.getInt("id"));
        p.setUsuarioId(rs.getInt("usuario_id"));
        p.setClienteNombre(rs.getString("cliente"));
        int cuponId = rs.getInt("cupon_id");
        p.setCuponId(rs.wasNull() ? null : cuponId);
        p.setCuponCodigo(rs.getString("cupon"));
        p.setFecha(rs.getTimestamp("fecha_pedido").toLocalDateTime());
        p.setFechaEntrega(rs.getDate("fecha_entrega").toLocalDate());
        p.setEstado(EstadoPedidoFactory.desdeCodigo(rs.getString("estado")));
        p.setReceptor(rs.getString("receptor"));
        p.setTelefono(rs.getString("telefono_contacto"));
        p.setDireccion(rs.getString("direccion_entrega"));
        p.setMensajeTarjeta(rs.getString("mensaje_tarjeta"));
        p.setMetodoPago(MetodoPago.valueOf(rs.getString("metodo_pago")));
        p.setSubtotal(rs.getBigDecimal("subtotal"));
        p.setDescuento(rs.getBigDecimal("descuento"));
        p.setEnvio(rs.getBigDecimal("envio"));
        p.setTotal(rs.getBigDecimal("total"));
        return p;
    }

    private List<Pedido> consultar(String sql, Object... params) {
        List<Pedido> lista = new ArrayList<>();
        try (PreparedStatement ps = JdbcUtil.con().prepareStatement(sql)) {
            JdbcUtil.enlazar(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new RepositorioException("No se pudieron cargar los pedidos", e);
        }
    }

    @Override
    public List<Pedido> listarPorUsuario(int usuarioId) {
        return consultar(SELECT + "WHERE p.usuario_id = ? ORDER BY p.fecha_pedido DESC, p.id DESC", usuarioId);
    }

    @Override
    public List<Pedido> listarTodos() {
        return consultar(SELECT + "ORDER BY p.fecha_pedido DESC, p.id DESC");
    }

    @Override
    public Pedido guardar(Pedido pedido) {
        Connection con = null;
        boolean autoCommit = true;
        try {
            con = JdbcUtil.con();
            autoCommit = con.getAutoCommit();
            con.setAutoCommit(false);

            String sql = "INSERT INTO pedido (usuario_id, cupon_id, fecha_pedido, fecha_entrega, estado, receptor, "
                    + "telefono_contacto, direccion_entrega, mensaje_tarjeta, metodo_pago, subtotal, descuento, "
                    + "envio, total) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                JdbcUtil.enlazar(ps, pedido.getUsuarioId(), pedido.getCuponId(),
                        Timestamp.valueOf(pedido.getFecha()), Date.valueOf(pedido.getFechaEntrega()),
                        pedido.getEstado().getCodigo(), pedido.getReceptor(), pedido.getTelefono(),
                        pedido.getDireccion(), pedido.getMensajeTarjeta(), pedido.getMetodoPago().name(),
                        pedido.getSubtotal(), pedido.getDescuento(), pedido.getEnvio(), pedido.getTotal());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        pedido.setId(keys.getInt(1));
                    }
                }
            }

            for (DetallePedido d : pedido.getDetalles()) {
                int detalleId;
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO detalle_pedido (pedido_id, producto_id, descripcion, cantidad, precio_unitario) "
                        + "VALUES (?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                    JdbcUtil.enlazar(ps, pedido.getId(), d.getProductoId(), d.getDescripcion(),
                            d.getCantidad(), d.getPrecioUnitario());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        detalleId = keys.getInt(1);
                    }
                }
                for (String codigo : d.getExtras()) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO detalle_extra (detalle_id, codigo, precio) VALUES (?,?,?)")) {
                        JdbcUtil.enlazar(ps, detalleId, codigo,
                                com.florencia.decorador.ExtraTipo.valueOf(codigo).getPrecio());
                        ps.executeUpdate();
                    }
                }
            }
            // El stock se descuenta en la MISMA transacción: o se guarda todo, o no se guarda nada.
            for (DetallePedido d : pedido.getDetalles()) {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE producto SET stock = stock - ? WHERE id = ? AND stock >= ?")) {
                    JdbcUtil.enlazar(ps, d.getCantidad(), d.getProductoId(), d.getCantidad());
                    if (ps.executeUpdate() == 0) {
                        throw new StockInsuficienteException(
                                "Stock insuficiente para el producto #" + d.getProductoId() + ".");
                    }
                }
            }
            con.commit();
            return pedido;
        } catch (SQLException e) {
            try {
                if (con != null) {
                    con.rollback();
                }
            } catch (SQLException ignorada) {
                // ya hay un error principal que informar
            }
            throw new RepositorioException(e instanceof StockInsuficienteException
                    ? e.getMessage() : "No se pudo registrar el pedido", e);
        } finally {
            try {
                if (con != null) {
                    con.setAutoCommit(autoCommit);
                }
            } catch (SQLException ignorada) {
                // nada más que hacer
            }
        }
    }

    @Override
    public void cargarDetalle(Pedido pedido) {
        List<DetallePedido> detalles = new ArrayList<>();
        try (PreparedStatement ps = JdbcUtil.con().prepareStatement(
                "SELECT id, producto_id, descripcion, cantidad, precio_unitario FROM detalle_pedido "
                + "WHERE pedido_id = ? ORDER BY id")) {
            ps.setInt(1, pedido.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetallePedido d = new DetallePedido();
                    d.setProductoId(rs.getInt("producto_id"));
                    d.setDescripcion(rs.getString("descripcion"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
                    int detalleId = rs.getInt("id");
                    try (PreparedStatement pe = JdbcUtil.con().prepareStatement(
                            "SELECT codigo FROM detalle_extra WHERE detalle_id = ?")) {
                        pe.setInt(1, detalleId);
                        try (ResultSet re = pe.executeQuery()) {
                            while (re.next()) {
                                d.getExtras().add(re.getString(1));
                            }
                        }
                    }
                    detalles.add(d);
                }
            }
            pedido.setDetalles(detalles);
        } catch (SQLException e) {
            throw new RepositorioException("No se pudo cargar el detalle del pedido", e);
        }
    }

    @Override
    public void actualizarEstado(int pedidoId, String codigoEstado) {
        try (PreparedStatement ps = JdbcUtil.con().prepareStatement("UPDATE pedido SET estado = ? WHERE id = ?")) {
            ps.setString(1, codigoEstado);
            ps.setInt(2, pedidoId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositorioException("No se pudo actualizar el estado del pedido", e);
        }
    }

    @Override
    public void registrarHistorial(int pedidoId, String codigoEstado, String nota) {
        try (PreparedStatement ps = JdbcUtil.con().prepareStatement(
                "INSERT INTO historial_pedido (pedido_id, estado, nota) VALUES (?,?,?)")) {
            JdbcUtil.enlazar(ps, pedidoId, codigoEstado, nota);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositorioException("No se pudo registrar el historial", e);
        }
    }

    @Override
    public int contarPorUsuario(int usuarioId) {
        try (PreparedStatement ps = JdbcUtil.con().prepareStatement(
                "SELECT COUNT(*) FROM pedido WHERE usuario_id = ? AND estado <> 'CANCELADO'")) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RepositorioException("No se pudo contar los pedidos", e);
        }
    }
}
