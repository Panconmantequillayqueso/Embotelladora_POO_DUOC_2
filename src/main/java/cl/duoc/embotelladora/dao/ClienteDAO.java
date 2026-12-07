package cl.duoc.embotelladora.dao;

import cl.duoc.embotelladora.modelo.Cliente;
import java.sql.SQLException;
import java.util.List;

public interface ClienteDAO {
    List<Cliente> listar() throws SQLException;
    void registrar(Cliente cliente) throws SQLException;
    void actualizar(Cliente cliente) throws SQLException;
    void eliminar(String rut) throws SQLException;
}
