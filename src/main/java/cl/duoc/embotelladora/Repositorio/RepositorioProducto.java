package cl.duoc.embotelladora.Repositorio;

import cl.duoc.embotelladora.modelo.GestionInventario;
import cl.duoc.embotelladora.modelo.Producto;
import cl.duoc.embotelladora.service.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class RepositorioProducto implements GestionInventario {

    @Override
    public void agregarStock(String codigo, int cantidad) {
        String sql = "SELECT * FROM producto ORDER BY codigo ASC";
        try (Connection cnx = ConexionDB.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery(sql))
        {
            while(rs.next()){
                if (rs.getString("codigo").equals(codigo)) {
                    int stockactual = rs.getInt("stock");
                    int stockagregado = stockactual + cantidad;
                    String sql2 = "UPDATE producto SET stock = ? WHERE codigo = ?";
                    PreparedStatement ps2 = cnx.prepareStatement(sql2);
                    ps2.setInt(1,stockagregado);
                    ps2.setString(2,codigo);
                    ps2.executeQuery();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void descontarStock(String codigo, int cantidad) {

    }

    @Override
    public void consultarStock(String codigo) {
        String sql = "SELECT * FROM producto ORDER BY codigo ASC";

        try(Connection cnx = ConexionDB.getConnection();
        PreparedStatement ps = cnx.prepareStatement(sql))
        ResultSet rs = ps.executeQuery();
        private ArrayList<Producto> productos = new ArrayList<>();
        {
            while (rs.next()){
                if(rs.getString("codigo").equals(codigo){
                    rs.getString(1)
                }
            }
        }
    }

    @Override
    public void listarProductos() {

    }
}
