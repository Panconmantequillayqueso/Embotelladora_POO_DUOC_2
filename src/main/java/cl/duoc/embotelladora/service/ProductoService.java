package cl.duoc.embotelladora.service;

import cl.duoc.embotelladora.Excepciones.ProductoDuplicadoException;
import cl.duoc.embotelladora.modelo.Producto;
import cl.duoc.embotelladora.repository.ProductoRepository;

import java.io.IOException;

public class ProductoService {
    private final ProductoRepository repositorio;

    public ProductoService(ProductoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public void registrar(Producto producto) throws IOException, ProductoDuplicadoException {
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
