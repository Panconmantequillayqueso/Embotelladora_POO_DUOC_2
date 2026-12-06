package cl.duoc.embotelladora.modelo;

import java.util.ArrayList;

public interface GestionInventario {
    void agregarStock(String codigo, int cantidad);
    void descontarStock(String codigo, int cantidad);
    void consultarStock(String codigo);
    void listarProductos();
}