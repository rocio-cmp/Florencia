package com.florencia.dao;

import com.florencia.modelo.Categoria;
import com.florencia.modelo.Paleta;
import com.florencia.modelo.TipoProducto;
import com.florencia.repositorio.CategoriaRepository;
import com.florencia.util.RepositorioException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO implements CategoriaRepository {

    private Categoria mapear(ResultSet rs) throws SQLException {
        return new Categoria(rs.getInt("id"), rs.getString("nombre"),
                TipoProducto.valueOf(rs.getString("arte_tipo")),
                Paleta.valueOf(rs.getString("arte_paleta")));
    }

    @Override
    public List<Categoria> listar() {
        List<Categoria> lista = new ArrayList<>();
        try (PreparedStatement ps = JdbcUtil.con().prepareStatement(
                "SELECT id, nombre, arte_tipo, arte_paleta FROM categoria ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new RepositorioException("No se pudieron cargar las categorías", e);
        }
    }

    @Override
    public Categoria buscarPorId(int id) {
        try (PreparedStatement ps = JdbcUtil.con().prepareStatement(
                "SELECT id, nombre, arte_tipo, arte_paleta FROM categoria WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new RepositorioException("No se pudo buscar la categoría", e);
        }
    }
}
