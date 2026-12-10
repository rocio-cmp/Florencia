package com.florencia.dao;

import com.florencia.fabrica.ProductoCreator;
import com.florencia.modelo.DatosProducto;
import com.florencia.modelo.Paleta;
import com.florencia.modelo.Producto;
import com.florencia.modelo.TipoProducto;
import com.florencia.repositorio.ProductoRepository;
import com.florencia.util.RepositorioException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de productos con JDBC. Usa la fábrica (Factory Method) para crear cada objeto. */
public class ProductoDAO implements ProductoRepository {

    private static final String SELECT =
            "SELECT id, categoria_id, nombre, descripcion, precio, stock, tipo, paleta, imagen, popular, activo "
            + "FROM producto ";

    private Producto mapear(ResultSet rs) throws SQLException {
        DatosProducto d = new DatosProducto();
        d.id = rs.getInt("id");
        d.categoriaId = rs.getInt("categoria_id");
        d.nombre = rs.getString("nombre");
        d.descripcion = rs.getString("descripcion");
        d.precio = rs.getBigDecimal("precio");
        d.stock = rs.getInt("stock");
        d.tipo = TipoProducto.valueOf(rs.getString("tipo"));
        d.paleta = Paleta.valueOf(rs.getString("paleta"));
        d.imagen = rs.getString("imagen");
        d.popular = rs.getBoolean("popular");
        d.activo = rs.getBoolean("activo");
        return ProductoCreator.de(d.tipo).crear(d);
    }

    private List<Producto> consultar(String sql, Object... params) {
        List<Producto> lista = new ArrayList<>();
        try (PreparedStatement ps = JdbcUtil.con().prepareStatement(sql)) {
            JdbcUtil.enlazar(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new RepositorioException("No se pudieron cargar los productos", e);
        }
    }

    @Override
    public List<Producto> listarActivos() {
        return consultar(SELECT + "WHERE activo = 1 ORDER BY id");
    }

    @Override
    public List<Producto> listarTodos() {
        return consultar(SELECT + "ORDER BY id");
    }

    @Override
    public List<Producto> listarPorCategoria(int categoriaId) {
        return consultar(SELECT + "WHERE activo = 1 AND categoria_id = ? ORDER BY id", categoriaId);
    }

    @Override
    public List<Producto> listarPopulares(int limite) {
        return consultar(SELECT + "WHERE activo = 1 AND popular = 1 ORDER BY id LIMIT ?", limite);
    }

    @Override
    public List<Producto> buscar(String texto) {
        String patron = "%" + texto.trim() + "%";
        return consultar(SELECT + "WHERE activo = 1 AND (nombre LIKE ? OR descripcion LIKE ?) ORDER BY nombre",
                patron, patron);
    }

    @Override
    public Producto buscarPorId(int id) {
        List<Producto> r = consultar(SELECT + "WHERE id = ?", id);
        return r.isEmpty() ? null : r.get(0);
    }

    @Override
    public Producto guardar(Producto p) {
        try {
            if (p.getId() == 0) {
                String sql = "INSERT INTO producto (categoria_id, nombre, descripcion, precio, stock, tipo, paleta, "
                        + "imagen, popular, activo) VALUES (?,?,?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = JdbcUtil.con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    JdbcUtil.enlazar(ps, p.getCategoriaId(), p.getNombre(), p.getDetalle(), p.getPrecio(),
                            p.getStock(), p.getTipo().name(), p.getPaleta().name(), p.getImagen(),
                            p.isPopular(), p.isActivo());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            p.setId(keys.getInt(1));
                        }
                    }
                }
            } else {
                String sql = "UPDATE producto SET categoria_id=?, nombre=?, descripcion=?, precio=?, stock=?, "
                        + "tipo=?, paleta=?, imagen=?, popular=?, activo=? WHERE id=?";
                try (PreparedStatement ps = JdbcUtil.con().prepareStatement(sql)) {
                    JdbcUtil.enlazar(ps, p.getCategoriaId(), p.getNombre(), p.getDetalle(), p.getPrecio(),
                            p.getStock(), p.getTipo().name(), p.getPaleta().name(), p.getImagen(),
                            p.isPopular(), p.isActivo(), p.getId());
                    ps.executeUpdate();
                }
            }
            return p;
        } catch (SQLException e) {
            throw new RepositorioException("No se pudo guardar el producto", e);
        }
    }

    @Override
    public void eliminar(int id) {
        try (PreparedStatement ps = JdbcUtil.con().prepareStatement("UPDATE producto SET activo = 0 WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositorioException("No se pudo eliminar el producto", e);
        }
    }

    @Override
    public void actualizarStock(int id, int delta) {
        try (PreparedStatement ps = JdbcUtil.con().prepareStatement(
                "UPDATE producto SET stock = stock + ? WHERE id = ?")) {
            ps.setInt(1, delta);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositorioException("No se pudo actualizar el stock", e);
        }
    }
}
