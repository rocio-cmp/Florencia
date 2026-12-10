package com.florencia.dao;

import com.florencia.repositorio.SuscriptorRepository;
import com.florencia.util.RepositorioException;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SuscriptorDAO implements SuscriptorRepository {

    @Override
    public boolean registrar(String email) {
        try (PreparedStatement ps = JdbcUtil.con().prepareStatement(
                "INSERT IGNORE INTO suscriptor (email) VALUES (?)")) {
            ps.setString(1, email);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositorioException("No se pudo registrar la suscripción", e);
        }
    }
}
