package cl.duoc.embotelladora.modelo;

public class BebidaCarbonatada extends Producto {
    private double nivelGasificacion;
    private String sabor;

    public BebidaCarbonatada(String codigo, String nombre, double precioUnitario, int stock, int volumenMl, double nivelGasificacion, String sabor) {
        super(codigo, nombre, precioUnitario, stock, volumenMl);
        this.setNivelGasificacion(nivelGasificacion);
        this.setSabor(sabor);
    }

    public double getNivelGasificacion() {return nivelGasificacion;}
    public void setNivelGasificacion(double nivelGasificacion) {
        if (nivelGasificacion > 100 || nivelGasificacion < 0) {
            throw new IllegalArgumentException("El nivel de gasificación debe ser un porcentaje.");
        } else {
            this.nivelGasificacion = nivelGasificacion;
        }
    }

    public String getSabor() {return sabor;}
    public void setSabor(String sabor) {
        if(sabor.trim().equals("")){
            throw new IllegalArgumentException("Introduzca sabor.");
        }else{
            this.sabor = sabor;
        }
    }

    @Override
    public double calcularPrecio() {
        double recargoGasificacion = (precioUnitario * nivelGasificacion)/100;
        return precioUnitario + recargoGasificacion;
    }

    @Override
    public String obtenerDescripcion() {return "Bebida carbonatada sabor " + sabor;}
}
