package cl.duoc.embotelladora.service;

import java.net.ConnectException;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {
    private static final String URL = "jdbc:mysql://localhost:3306/embotelladora";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionDB(){}

    public static Connection getConnection() throws SQLException{
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
