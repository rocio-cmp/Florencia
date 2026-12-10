package com.florencia.dao;

import com.florencia.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** Utilidades JDBC compartidas por los DAO (evita repetir código). */
final class JdbcUtil {

    private JdbcUtil() {
    }

    static Connection con() throws SQLException {
        return DatabaseConnection.getInstancia().getConexion();
    }

    static void enlazar(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
