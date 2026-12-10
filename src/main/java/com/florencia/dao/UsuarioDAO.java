package com.florencia.dao;

import com.florencia.modelo.Rol;
import com.florencia.modelo.Usuario;
import com.florencia.repositorio.UsuarioRepository;
import com.florencia.util.RepositorioException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO implements UsuarioRepository {

    private static final String SELECT = "SELECT id, nombre, email, telefono, password_hash, rol FROM usuario ";

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNombre(rs.getString("nombre"));
        u.setEmail(rs.getString("email"));
        u.setTelefono(rs.getString("telefono"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRol(Rol.valueOf(rs.getString("rol")));
        return u;
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        try (PreparedStatement ps = JdbcUtil.con().prepareStatement(SELECT + "WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new RepositorioException("No se pudo consultar el usuario", e);
        }
    }

    @Override
    public List<Usuario> listarTodos() {
        List<Usuario> lista = new ArrayList<>();
        try (PreparedStatement ps = JdbcUtil.con().prepareStatement(SELECT + "ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new RepositorioException("No se pudieron cargar los usuarios", e);
        }
    }

    @Override
    public Usuario guardar(Usuario u) {
        String sql = "INSERT INTO usuario (nombre, email, telefono, password_hash, rol) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = JdbcUtil.con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            JdbcUtil.enlazar(ps, u.getNombre(), u.getEmail(), u.getTelefono(), u.getPasswordHash(), u.getRol().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    u.setId(keys.getInt(1));
                }
            }
            return u;
        } catch (SQLException e) {
            throw new RepositorioException("No se pudo registrar el usuario", e);
        }
    }

    @Override
    public void actualizarRol(int usuarioId, String rol) {
        try (PreparedStatement ps = JdbcUtil.con().prepareStatement("UPDATE usuario SET rol = ? WHERE id = ?")) {
            ps.setString(1, rol);
            ps.setInt(2, usuarioId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositorioException("No se pudo cambiar el rol", e);
        }
    }
}
