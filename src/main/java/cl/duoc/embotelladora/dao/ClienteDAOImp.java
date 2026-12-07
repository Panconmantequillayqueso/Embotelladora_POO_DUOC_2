package cl.duoc.embotelladora.dao;

import cl.duoc.embotelladora.modelo.Cliente;
import cl.duoc.embotelladora.service.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImp implements ClienteDAO {

    @Override
    public List<Cliente> listar() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection cnx = ConexionDB.getConnection();
             PreparedStatement ps = cnx.prepareStatement("SELECT rut, nombre, direccion, telefono FROM cliente ORDER BY rut");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(rs.getString("rut"), rs.getString("nombre"),
                        rs.getString("direccion"), rs.getString("telefono")));
            }
        }
        return clientes;
    }

    @Override
    public void registrar(Cliente cliente) throws SQLException {
        try {
            guardar("INSERT INTO cliente (nombre, direccion, telefono, rut) VALUES (?, ?, ?, ?)", cliente);
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == 1062) {
                throw new SQLException("El RUT ya está registrado.", e);
            }
            throw e;
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws SQLException {
        guardar("UPDATE cliente SET nombre = ?, direccion = ?, telefono = ? WHERE rut = ?", cliente);
    }

    @Override
    public void eliminar(String rut) throws SQLException {
        try (Connection cnx = ConexionDB.getConnection();
             PreparedStatement ps = cnx.prepareStatement("DELETE FROM cliente WHERE rut = ?")) {
            ps.setString(1, rut);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No existe el cliente " + rut + ".");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("El cliente está asociado a un despacho.", e);
        }
    }

    private void guardar(String sql, Cliente cliente) throws SQLException {
        try (Connection cnx = ConexionDB.getConnection(); PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getDireccion());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getRut());
            if (ps.executeUpdate() == 0) {
                try (PreparedStatement consulta = cnx.prepareStatement("SELECT rut FROM cliente WHERE rut = ?")) {
                    consulta.setString(1, cliente.getRut());
                    try (ResultSet rs = consulta.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("No existe el cliente " + cliente.getRut() + ".");
                        }
                    }
                }
            }
        }
    }
}
