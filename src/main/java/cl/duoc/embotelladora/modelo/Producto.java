package cl.duoc.embotelladora.modelo;


import java.util.InputMismatchException;

public abstract class Producto {
    private String codigo;
    private String nombre;
    private double precioUnitario;
    private int stock;
    private int volumenMl;

//Constructores
    private Producto() {
    }

    public Producto(String codigo, String nombre, double precioUnitario, int stock, int volumenMl) {
        this.setCodigo(codigo);
        this.setNombre(nombre);
        this.setPrecioUnitario(precioUnitario);
        this.setStock(stock);
        this.setVolumenMl(volumenMl);
    }

    //Getters y Setters
    public String getCodigo() {
        return codigo;
    }
    public void setCodigo(String codigo) {
            this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }
    public void setPrecioUnitario(double precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public int getStock() {
        return stock;
    }
    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getVolumenMl() {
        return volumenMl;
    }
    public void setVolumenMl(int volumenMl) {
        this.volumenMl = volumenMl;
    }

    //Métodos
    public abstract double calcularPrecio();

    public abstract String obtenerDescripcion();

    public void agregarStock(int stock){
        if (stock > 0){
            try {
                int stockActual = getStock();
                setStock(stock+stockActual);
            }catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void descontarStock(int stock){
        if (stock > 0){
            try {
                int stockActual = getStock();
                if(stockActual < stock){
                    System.out.println("Stock a descontar es mayor a stock actual.");
                    return;
                }else {
                    setStock(stockActual-stock);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}
