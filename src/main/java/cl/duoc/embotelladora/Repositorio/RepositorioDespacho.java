package cl.duoc.embotelladora.Repositorio;

import cl.duoc.embotelladora.dao.DespachoDAO;
import cl.duoc.embotelladora.dao.DespachoDAOImp;
import cl.duoc.embotelladora.modelo.Despacho;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class RepositorioDespacho {
    private final DespachoDAO dao = new DespachoDAOImp();

    public List<Despacho> listar() throws SQLException { return dao.listar(); }
    public void crear(String numero, LocalDate fecha, String rut) throws SQLException { dao.crear(numero, fecha, rut); }
    public void agregarProducto(String numero, String codigo, int cantidad) throws SQLException {
        dao.agregarProducto(numero, codigo, cantidad);
    }
    public void quitarProducto(String numero, String codigo) throws SQLException { dao.quitarProducto(numero, codigo); }
    public void confirmar(String numero) throws SQLException { dao.confirmar(numero); }
    public void cancelar(String numero) throws SQLException { dao.cancelar(numero); }
}
