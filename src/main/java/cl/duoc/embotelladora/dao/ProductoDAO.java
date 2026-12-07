package cl.duoc.embotelladora.dao;

import cl.duoc.embotelladora.modelo.GestionInventario;
import cl.duoc.embotelladora.modelo.Producto;

import java.sql.SQLException;

public interface ProductoDAO extends GestionInventario {
    void registrar(Producto producto) throws SQLException;
    void actualizar(String codigo, String nombre, double precio, int volumen) throws SQLException;
    void eliminar(String codigo) throws SQLException;
}
