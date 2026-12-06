package cl.duoc.embotelladora.modelo;

import cl.duoc.embotelladora.Excepciones.StockInsuficienteException;

public class DetalleDespacho {
    private Producto producto;
    private int cantidad;
    private double precioUnitario;

    public DetalleDespacho(Producto producto, int cantidad, double precioUnitario) {
        this.setProducto(producto);
        this.setCantidad(cantidad);
        this.setPrecioUnitario(precioUnitario);
    }

    public int getCantidad() {return cantidad;}
    public void setCantidad(int cantidad) {this.cantidad = cantidad;}

    public double getPrecioUnitario() {return precioUnitario;}
    public void setPrecioUnitario(double precioUnitario) {this.precioUnitario = precioUnitario;}

    public Producto getProducto() {return producto;}
    public void setProducto(Producto producto) {this.producto = producto;}

    public double calcularSubtotal(){
        return precioUnitario * cantidad;
    }

    public int validarCantidad(){
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        if (cantidad > producto.getStock()){
            throw new StockInsuficienteException("No hay suficiente stock.");
        }else{
            return cantidad;
        }
    }
}
