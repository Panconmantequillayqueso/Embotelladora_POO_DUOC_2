package cl.duoc.embotelladora.Repositorio;

import cl.duoc.embotelladora.dao.ClienteDAO;
import cl.duoc.embotelladora.dao.ClienteDAOImp;
import cl.duoc.embotelladora.modelo.Cliente;
import java.sql.SQLException;
import java.util.List;

public class RepositorioCliente {
    private final ClienteDAO dao = new ClienteDAOImp();

    public List<Cliente> listar() throws SQLException { return dao.listar(); }
    public void registrar(Cliente cliente) throws SQLException { dao.registrar(cliente); }
    public void actualizar(Cliente cliente) throws SQLException { dao.actualizar(cliente); }
    public void eliminar(String rut) throws SQLException { dao.eliminar(rut); }
}
