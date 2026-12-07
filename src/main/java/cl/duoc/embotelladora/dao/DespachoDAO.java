package cl.duoc.embotelladora.dao;

import cl.duoc.embotelladora.modelo.Despacho;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface DespachoDAO {
    List<Despacho> listar() throws SQLException;
    void crear(String numero, LocalDate fecha, String rut) throws SQLException;
    void agregarProducto(String numero, String codigo, int cantidad) throws SQLException;
    void quitarProducto(String numero, String codigo) throws SQLException;
    void confirmar(String numero) throws SQLException;
    void cancelar(String numero) throws SQLException;
}
