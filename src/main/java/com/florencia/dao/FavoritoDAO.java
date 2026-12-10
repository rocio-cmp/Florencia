package com.florencia.dao;

import com.florencia.repositorio.FavoritoRepository;
import com.florencia.util.RepositorioException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public class FavoritoDAO implements FavoritoRepository {

    @Override
    public Set<Integer> idsPorUsuario(int usuarioId) {
        Set<Integer> ids = new HashSet<>();
        try (PreparedStatement ps = JdbcUtil.con().prepareStatement(
                "SELECT producto_id FROM favorito WHERE usuario_id = ?")) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt(1));
                }
            }
            return ids;
        } catch (SQLException e) {
            throw new RepositorioException("No se pudieron cargar los favoritos", e);
        }
    }

    @Override
    public void agregar(int usuarioId, int productoId) {
        try (PreparedStatement ps = JdbcUtil.con().prepareStatement(
                "INSERT IGNORE INTO favorito (usuario_id, producto_id) VALUES (?,?)")) {
            ps.setInt(1, usuarioId);
            ps.setInt(2, productoId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositorioException("No se pudo agregar a favoritos", e);
        }
    }

    @Override
    public void quitar(int usuarioId, int productoId) {
        try (PreparedStatement ps = JdbcUtil.con().prepareStatement(
                "DELETE FROM favorito WHERE usuario_id = ? AND producto_id = ?")) {
            ps.setInt(1, usuarioId);
            ps.setInt(2, productoId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositorioException("No se pudo quitar de favoritos", e);
        }
    }
}
