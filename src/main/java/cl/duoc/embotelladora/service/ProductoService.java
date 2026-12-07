package cl.duoc.embotelladora.service;

import cl.duoc.embotelladora.Excepciones.ProductoDuplicadoException;
import cl.duoc.embotelladora.modelo.Producto;

import cl.duoc.embotelladora.Repositorio.RepositorioProducto;
import java.sql.SQLException;

public class ProductoService {
    private final RepositorioProducto repositorio;

    public ProductoService(RepositorioProducto repositorio) {
        this.repositorio = repositorio;
    }

    public void registrar(Producto producto) throws SQLException, ProductoDuplicadoException {
        if (producto.getCodigo().isBlank() || producto.getNombre().isBlank()) {
            throw new IllegalArgumentException("Ingresa el código y el nombre.");
        }
        if (!Double.isFinite(producto.getPrecioUnitario()) || producto.getPrecioUnitario() <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser mayor que cero.");
        }
        if (producto.getStock() < 0) {
            throw new IllegalArgumentException("El stock inicial debe ser cero o mayor.");
        }
        if (producto.getVolumenMl() <= 0) {
            throw new IllegalArgumentException("El volumen debe ser mayor que cero.");
        }
        repositorio.registrar(producto);
    }
}
