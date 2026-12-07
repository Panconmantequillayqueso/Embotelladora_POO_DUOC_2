package cl.duoc.embotelladora.modelo;

import java.sql.SQLException;
import java.util.List;

public interface GestionInventario {
    void agregarStock(String codigo, int cantidad) throws SQLException;
    void descontarStock(String codigo, int cantidad) throws SQLException;
    int consultarStock(String codigo) throws SQLException;
    List<Producto> listarProductos() throws SQLException;
}
