package cl.duoc.embotelladora.dao;

import cl.duoc.embotelladora.Excepciones.ProductoDuplicadoException;
import cl.duoc.embotelladora.Excepciones.ProductoNoEncontradoException;
import cl.duoc.embotelladora.Excepciones.StockInsuficienteException;
import cl.duoc.embotelladora.modelo.AguaEmbotellada;
import cl.duoc.embotelladora.modelo.BebidaCarbonatada;
import cl.duoc.embotelladora.modelo.BebidaNatural;
import cl.duoc.embotelladora.modelo.Producto;
import cl.duoc.embotelladora.service.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAOImp implements ProductoDAO {

    @Override
    public List<Producto> listarProductos() throws SQLException {
        List<Producto> productos = new ArrayList<>();
        try (Connection cnx = ConexionDB.getConnection();
             PreparedStatement ps = cnx.prepareStatement("SELECT * FROM producto ORDER BY codigo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        }
        return productos;
    }

    static Producto mapearProducto(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre");
        double precio = rs.getDouble("precio_unitario");
        int stock = rs.getInt("stock");
        int volumen = rs.getInt("volumen_ml");
        if (rs.getString("tipo_agua") != null) {
            return new AguaEmbotellada(codigo, nombre, precio, stock, volumen,
                    rs.getString("origen"), rs.getString("tipo_agua"));
        }
        if (rs.getObject("porcentaje_fruta") != null) {
            return new BebidaNatural(codigo, nombre, precio, stock, volumen,
                    rs.getDouble("porcentaje_fruta"), rs.getBoolean("contiene_conservantes"));
        }
        if (rs.getObject("nivel_gasificacion") != null) {
            return new BebidaCarbonatada(codigo, nombre, precio, stock, volumen,
                    rs.getDouble("nivel_gasificacion"), rs.getString("sabor"));
        }
        throw new SQLException("El producto " + codigo + " no tiene un tipo identificable.");
    }

    @Override
    public void registrar(Producto producto) throws SQLException {
        String valores;
        if (producto instanceof BebidaCarbonatada) {
            valores = "?, ?, ?, ?, ?, ?, ?, NULL, NULL, NULL, NULL";
        } else if (producto instanceof BebidaNatural) {
            valores = "?, ?, ?, ?, ?, NULL, NULL, ?, ?, NULL, NULL";
        } else if (producto instanceof AguaEmbotellada) {
            valores = "?, ?, ?, ?, ?, NULL, NULL, NULL, NULL, ?, ?";
        } else {
            throw new IllegalArgumentException("Tipo de producto inválido.");
        }
        String sql = "INSERT INTO producto (codigo, nombre, precio_unitario, stock, volumen_ml, "
                + "nivel_gasificacion, sabor, porcentaje_fruta, contiene_conservantes, tipo_agua, origen) "
                + "VALUES (" + valores + ")";
        try (Connection cnx = ConexionDB.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getNombre());
            ps.setDouble(3, producto.getPrecioUnitario());
            ps.setInt(4, producto.getStock());
            ps.setInt(5, producto.getVolumenMl());
            if (producto instanceof BebidaCarbonatada bebida) {
                ps.setDouble(6, bebida.getNivelGasificacion());
                ps.setString(7, bebida.getSabor());
            } else if (producto instanceof BebidaNatural bebida) {
                ps.setDouble(6, bebida.getPorcentajeFruta());
                ps.setBoolean(7, bebida.isContieneConservantes());
            } else if (producto instanceof AguaEmbotellada agua) {
                ps.setString(6, agua.getTipoAgua());
                ps.setString(7, agua.getOrigen());
            }
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == 1062) {
                throw new ProductoDuplicadoException("El código " + producto.getCodigo() + " ya está registrado.");
            }
            throw e;
        }
    }

    @Override
    public void actualizar(String codigo, String nombre, double precio, int volumen) throws SQLException {
        if (nombre == null || nombre.isBlank() || !Double.isFinite(precio) || precio <= 0 || volumen <= 0) {
            throw new IllegalArgumentException("Completa el nombre y usa un precio y un volumen positivos.");
        }
        String sql = "UPDATE producto SET nombre = ?, precio_unitario = ?, volumen_ml = ? WHERE codigo = ?";
        try (Connection cnx = ConexionDB.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, nombre.trim());
            ps.setDouble(2, precio);
            ps.setInt(3, volumen);
            ps.setString(4, codigo);
            if (ps.executeUpdate() == 0) {
                consultarStock(cnx, codigo);
            }
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        try (Connection cnx = ConexionDB.getConnection();
             PreparedStatement ps = cnx.prepareStatement("DELETE FROM producto WHERE codigo = ?")) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new ProductoNoEncontradoException("No existe el producto " + codigo + ".");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("El producto está asociado a un despacho y no se puede eliminar.", e);
        }
    }

    @Override
    public void agregarStock(String codigo, int cantidad) throws SQLException {
        validarCantidad(cantidad);
        try (Connection cnx = ConexionDB.getConnection();
             PreparedStatement ps = cnx.prepareStatement("UPDATE producto SET stock = stock + ? WHERE codigo = ?")) {
            ps.setInt(1, cantidad);
            ps.setString(2, codigo);
            if (ps.executeUpdate() == 0) {
                throw new ProductoNoEncontradoException("No existe el producto " + codigo + ".");
            }
        }
    }

    @Override
    public void descontarStock(String codigo, int cantidad) throws SQLException {
        validarCantidad(cantidad);
        String sql = "UPDATE producto SET stock = stock - ? WHERE codigo = ? AND stock >= ?";
        try (Connection cnx = ConexionDB.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setString(2, codigo);
            ps.setInt(3, cantidad);
            if (ps.executeUpdate() == 0) {
                consultarStock(cnx, codigo);
                throw new StockInsuficienteException("Stock insuficiente para " + codigo + ".");
            }
        }
    }

    @Override
    public int consultarStock(String codigo) throws SQLException {
        try (Connection cnx = ConexionDB.getConnection()) {
            return consultarStock(cnx, codigo);
        }
    }

    private int consultarStock(Connection cnx, String codigo) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement("SELECT stock FROM producto WHERE codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("stock");
                }
            }
        }
        throw new ProductoNoEncontradoException("No existe el producto " + codigo + ".");
    }

    private void validarCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
    }
}
