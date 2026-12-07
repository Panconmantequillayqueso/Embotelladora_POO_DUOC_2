package cl.duoc.embotelladora.modelo;

import cl.duoc.embotelladora.Excepciones.StockInsuficienteException;

public abstract class Producto {
    protected String codigo;
    protected String nombre;
    protected double precioUnitario;
    protected int stock;
    protected int volumenMl;

//Constructor
    public Producto(String codigo, String nombre, double precioUnitario, int stock, int volumenMl) {
        this.setCodigo(codigo);
        this.setNombre(nombre);
        this.setPrecioUnitario(precioUnitario);
        this.setStock(stock);
        this.setVolumenMl(volumenMl);
    }

    //Getters y Setters
    public String getCodigo() {return codigo;}
        public void setCodigo(String codigo) {
            if(codigo.trim().equals("")){
            throw new IllegalArgumentException("Introduzca un código.");
        }else {
            this.codigo = codigo;
        }
    }

    public String getNombre() {return nombre;}
    public void setNombre(String nombre) {
        if(nombre.trim().equals("")){
            throw new IllegalArgumentException("Introduzca un nombre.");
        }else {
            this.nombre = nombre;
        }
    }

    public double getPrecioUnitario() {return precioUnitario;}
    public void setPrecioUnitario(double precioUnitario) {
        if (!Double.isFinite(precioUnitario) || precioUnitario <= 0){
            throw new IllegalArgumentException("El precio no puede ser cero o negativo.");
        }else {
            this.precioUnitario = precioUnitario;
        }
    }

    public int getStock() {return stock;}
    public void setStock(int stock) {
            if(stock < 0){
                throw new StockInsuficienteException("El stock inicial no puede ser negativo.");
            }else {
               this.stock = stock;
            }
        }

    public int getVolumenMl() {return volumenMl;}
    public void setVolumenMl(int volumenMl) {
        if (volumenMl <= 0){
            throw new IllegalArgumentException("El volumen debe ser mayor a cero.");
        }else {
            this.volumenMl = volumenMl;
        }
    }

    //Métodos
    public abstract double calcularPrecio();

    public abstract String obtenerDescripcion();

    public void agregarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        setStock(Math.addExact(stock, cantidad));
    }

    public void descontarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        if (cantidad > stock) {
            throw new StockInsuficienteException("Stock insuficiente.");
        }
        setStock(stock - cantidad);
    }
}
