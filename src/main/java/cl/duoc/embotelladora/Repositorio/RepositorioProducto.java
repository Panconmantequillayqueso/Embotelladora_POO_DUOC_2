package cl.duoc.embotelladora.Repositorio;

import cl.duoc.embotelladora.dao.ProductoDAO;
import cl.duoc.embotelladora.dao.ProductoDAOImp;
import cl.duoc.embotelladora.modelo.GestionInventario;
import cl.duoc.embotelladora.modelo.Producto;

import java.sql.SQLException;
import java.util.List;

public class RepositorioProducto implements GestionInventario {
    private final ProductoDAO dao = new ProductoDAOImp();

    public void registrar(Producto producto) throws SQLException {
        dao.registrar(producto);
    }

    public void actualizar(String codigo, String nombre, double precio, int volumen) throws SQLException {
        dao.actualizar(codigo, nombre, precio, volumen);
    }

    public void eliminar(String codigo) throws SQLException {
        dao.eliminar(codigo);
    }

    @Override
    public List<Producto> listarProductos() throws SQLException {
        return dao.listarProductos();
    }

    @Override
    public int consultarStock(String codigo) throws SQLException {
        return dao.consultarStock(codigo);
    }

    @Override
    public void agregarStock(String codigo, int cantidad) throws SQLException {
        dao.agregarStock(codigo, cantidad);
    }

    @Override
    public void descontarStock(String codigo, int cantidad) throws SQLException {
        dao.descontarStock(codigo, cantidad);
    }
}
