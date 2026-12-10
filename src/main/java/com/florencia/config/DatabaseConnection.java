package com.florencia.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Patrón SINGLETON (creacional): una única instancia administra la conexión a MySQL
 * para toda la aplicación. Lee los datos de conexión de config.properties.
 */
public final class DatabaseConnection {

    private static DatabaseConnection instancia;

    private final String url;
    private final String usuario;
    private final String clave;
    private Connection conexion;

    private DatabaseConnection() {
        Properties p = new Properties();
        try (InputStream in = DatabaseConnection.class.getResourceAsStream("/config.properties")) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer config.properties", e);
        }
        this.url = p.getProperty("db.url", "jdbc:mysql://localhost:3306/florencia_db");
        this.usuario = p.getProperty("db.user", "root");
        this.clave = p.getProperty("db.password", "");
    }

    public static synchronized DatabaseConnection getInstancia() {
        if (instancia == null) {
            instancia = new DatabaseConnection();
        }
        return instancia;
    }

    /** Devuelve la conexión abierta; si se cerró o cayó, la vuelve a crear. */
    public synchronized Connection getConexion() throws SQLException {
        if (conexion == null || conexion.isClosed() || !conexion.isValid(2)) {
            conexion = DriverManager.getConnection(url, usuario, clave);
        }
        return conexion;
    }

    /** Prueba la conexión al iniciar la aplicación. */
    public void probar() throws SQLException {
        getConexion();
    }
}
