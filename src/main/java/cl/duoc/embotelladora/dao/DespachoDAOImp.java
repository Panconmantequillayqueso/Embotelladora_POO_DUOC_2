package cl.duoc.embotelladora.dao;

import cl.duoc.embotelladora.Excepciones.DespachoInvalidoException;
import cl.duoc.embotelladora.Excepciones.ProductoNoEncontradoException;
import cl.duoc.embotelladora.Excepciones.StockInsuficienteException;
import cl.duoc.embotelladora.modelo.Cliente;
import cl.duoc.embotelladora.modelo.Despacho;
import cl.duoc.embotelladora.modelo.DetalleDespacho;
import cl.duoc.embotelladora.modelo.Producto;
import cl.duoc.embotelladora.service.ConexionDB;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DespachoDAOImp implements DespachoDAO {

    @Override
    public List<Despacho> listar() throws SQLException {
        List<Despacho> despachos = new ArrayList<>();
        String sql = "SELECT d.numero_despacho, d.fecha, d.estado, c.rut, c.nombre, c.direccion, c.telefono "
                + "FROM despacho d JOIN cliente c ON c.rut = d.cliente ORDER BY d.fecha DESC, d.numero_despacho";
        try (Connection cnx = ConexionDB.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre"),
                        rs.getString("direccion"), rs.getString("telefono"));
                Despacho despacho = new Despacho(rs.getDate("fecha").toLocalDate(), rs.getString("numero_despacho"),
                        cliente, Despacho.EstadoDespacho.valueOf(rs.getString("estado")));
                for (DetalleDespacho detalle : detalles(cnx, despacho.getNumeroDespacho(), false)) {
                    despacho.setDetalles(detalle);
                }
                despachos.add(despacho);
            }
        }
        return despachos;
    }

    @Override
    public void crear(String numero, LocalDate fecha, String rut) throws SQLException {
        if (numero == null || numero.isBlank() || fecha == null || rut == null || rut.isBlank()) {
            throw new DespachoInvalidoException("Ingresa el número, la fecha y el cliente.");
        }
        String sql = "INSERT INTO despacho (numero_despacho, fecha, cliente, estado) VALUES (?, ?, ?, 'PENDIENTE')";
        try (Connection cnx = ConexionDB.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, numero.trim());
            ps.setDate(2, Date.valueOf(fecha));
            ps.setString(3, rut);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == 1062) {
                throw new DespachoInvalidoException("El número de despacho ya existe.");
            }
            throw new SQLException("No se pudo crear el despacho con el cliente seleccionado.", e);
        }
    }

    @Override
    public void agregarProducto(String numero, String codigo, int cantidad) throws SQLException {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        try (Connection cnx = ConexionDB.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                bloquearPendiente(cnx, numero);
                Producto producto;
                try (PreparedStatement ps = cnx.prepareStatement("SELECT * FROM producto WHERE codigo = ?")) {
                    ps.setString(1, codigo);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new ProductoNoEncontradoException("No existe el producto " + codigo + ".");
                        }
                        producto = ProductoDAOImp.mapearProducto(rs);
                    }
                }
                String actualizar = "UPDATE detalle_despacho SET cantidad = cantidad + ? WHERE despacho = ? AND producto = ?";
                try (PreparedStatement ps = cnx.prepareStatement(actualizar)) {
                    ps.setInt(1, cantidad);
                    ps.setString(2, numero);
                    ps.setString(3, codigo);
                    if (ps.executeUpdate() == 0) {
                        String insertar = "INSERT INTO detalle_despacho (despacho, producto, cantidad, precio_unitario)"
                                + " VALUES (?, ?, ?, ?)";
                        try (PreparedStatement nuevo = cnx.prepareStatement(insertar)) {
                            nuevo.setString(1, numero);
                            nuevo.setString(2, codigo);
                            nuevo.setInt(3, cantidad);
                            nuevo.setDouble(4, producto.calcularPrecio());
                            nuevo.executeUpdate();
                        }
                    }
                }
                cnx.commit();
            } catch (SQLException | RuntimeException e) {
                revertir(cnx, e);
                throw e;
            }
        }
    }

    @Override
    public void quitarProducto(String numero, String codigo) throws SQLException {
        try (Connection cnx = ConexionDB.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                bloquearPendiente(cnx, numero);
                try (PreparedStatement ps = cnx.prepareStatement(
                        "DELETE FROM detalle_despacho WHERE despacho = ? AND producto = ?")) {
                    ps.setString(1, numero);
                    ps.setString(2, codigo);
                    if (ps.executeUpdate() == 0) {
                        throw new DespachoInvalidoException("El producto no está en el despacho.");
                    }
                }
                cnx.commit();
            } catch (SQLException | RuntimeException e) {
                revertir(cnx, e);
                throw e;
            }
        }
    }

    @Override
    public void confirmar(String numero) throws SQLException {
        try (Connection cnx = ConexionDB.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                bloquearPendiente(cnx, numero);
                List<DetalleDespacho> lineas = detalles(cnx, numero, true);
                if (lineas.isEmpty()) {
                    throw new DespachoInvalidoException("Agrega al menos un producto antes de confirmar.");
                }
                for (DetalleDespacho detalle : lineas) {
                    if (detalle.getCantidad() > detalle.getProducto().getStock()) {
                        throw new StockInsuficienteException("Stock insuficiente para "
                                + detalle.getProducto().getCodigo() + ".");
                    }
                }
                String sql = "UPDATE producto SET stock = stock - ? WHERE codigo = ? AND stock >= ?";
                try (PreparedStatement ps = cnx.prepareStatement(sql)) {
                    for (DetalleDespacho detalle : lineas) {
                        ps.setInt(1, detalle.getCantidad());
                        ps.setString(2, detalle.getProducto().getCodigo());
                        ps.setInt(3, detalle.getCantidad());
                        if (ps.executeUpdate() != 1) {
                            throw new StockInsuficienteException("El stock cambió durante la confirmación.");
                        }
                    }
                }
                cambiarEstado(cnx, numero, "CONFIRMADO");
                cnx.commit();
            } catch (SQLException | RuntimeException e) {
                revertir(cnx, e);
                throw e;
            }
        }
    }

    @Override
    public void cancelar(String numero) throws SQLException {
        try (Connection cnx = ConexionDB.getConnection()) {
            cambiarEstado(cnx, numero, "CANCELADO");
        }
    }

    private List<DetalleDespacho> detalles(Connection cnx, String numero, boolean bloquearProductos)
            throws SQLException {
        String sql = "SELECT p.*, dd.cantidad, dd.precio_unitario AS precio_aplicado "
                + "FROM detalle_despacho dd JOIN producto p ON p.codigo = dd.producto "
                + "WHERE dd.despacho = ? ORDER BY p.codigo";
        if (bloquearProductos) {
            sql += " FOR UPDATE";
        }
        List<DetalleDespacho> lineas = new ArrayList<>();
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lineas.add(new DetalleDespacho(ProductoDAOImp.mapearProducto(rs),
                            rs.getInt("cantidad"), rs.getDouble("precio_aplicado")));
                }
            }
        }
        return lineas;
    }

    private void bloquearPendiente(Connection cnx, String numero) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement(
                "SELECT estado FROM despacho WHERE numero_despacho = ? FOR UPDATE")) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !"PENDIENTE".equals(rs.getString("estado"))) {
                    throw new DespachoInvalidoException("Selecciona un despacho pendiente.");
                }
            }
        }
    }

    private void cambiarEstado(Connection cnx, String numero, String estado) throws SQLException {
        String sql = "UPDATE despacho SET estado = ? WHERE numero_despacho = ? AND estado = 'PENDIENTE'";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setString(2, numero);
            if (ps.executeUpdate() != 1) {
                throw new DespachoInvalidoException("Solo se puede cambiar el estado de un despacho pendiente.");
            }
        }
    }

    private void revertir(Connection cnx, Exception errorOriginal) {
        try {
            cnx.rollback();
        } catch (SQLException errorRollback) {
            errorOriginal.addSuppressed(errorRollback);
        }
    }
}
