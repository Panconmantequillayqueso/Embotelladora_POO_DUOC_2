package cl.duoc.embotelladora.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionDB {
    private ConexionDB() {
    }

    public static Connection getConnection() throws SQLException {
        String url = System.getProperty("embotelladora.jdbc.url", "jdbc:mysql://localhost:3306/embotelladora");
        String usuario = System.getProperty("embotelladora.jdbc.usuario", "root");
        String clave = System.getProperty("embotelladora.jdbc.clave", "");
        return DriverManager.getConnection(url, usuario, clave);
    }
}
