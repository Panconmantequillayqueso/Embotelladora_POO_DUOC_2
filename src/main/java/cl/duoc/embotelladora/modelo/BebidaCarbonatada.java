package cl.duoc.embotelladora.modelo;

public class BebidaCarbonatada extends Producto {
    private double nivelGasificacion;
    private String sabor;

    public BebidaCarbonatada(String codigo, String nombre, double precioUnitario, int stock, int volumenMl, double nivelGasificacion, String sabor) {
        super(codigo, nombre, precioUnitario, stock, volumenMl);
        this.setNivelGasificacion(nivelGasificacion);
        this.setSabor(sabor);
    }

    public double getNivelGasificacion() {
        return nivelGasificacion;
    }
    public void setNivelGasificacion(double nivelGasificacion) {
        this.nivelGasificacion = nivelGasificacion;
    }

    public String getSabor() {
        return sabor;
    }
    public void setSabor(String sabor) {
        this.sabor = sabor;
    }

    @Override
    public double calcularPrecio() {
        return 0;
    }

    @Override
    public String obtenerDescripcion() {
        return "";
    }
}
