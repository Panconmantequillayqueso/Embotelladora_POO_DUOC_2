package cl.duoc.embotelladora.modelo;

import java.time.LocalDate;
import java.util.ArrayList;

public class Despacho {
    private String numeroDespacho;
    private LocalDate fecha;
    private Cliente cliente;
    private ArrayList<DetalleDespacho> detalles = new ArrayList<>();
    private EstadoDespacho estado;
    public enum EstadoDespacho{
        PENDIENTE,
        CONFIRMADO,
        CANCELADO
    }

    public Despacho(LocalDate fecha, String numeroDespacho, Cliente cliente, EstadoDespacho estado) {
        this.setFecha(fecha);
        this.setNumeroDespacho(numeroDespacho);
        this.setCliente(cliente);
        this.setEstado(estado);
    }

    public String getNumeroDespacho() {return numeroDespacho;}
    public void setNumeroDespacho(String numeroDespacho) {this.numeroDespacho = numeroDespacho;}

    public LocalDate getFecha() {return fecha;}
    public void setFecha(LocalDate fecha) {this.fecha = fecha;}

    public Cliente getCliente() {return cliente;}
    public void setCliente(Cliente cliente) {this.cliente = cliente;}

    public ArrayList<DetalleDespacho> getDetalles() {return detalles;}
    public void setDetalles(DetalleDespacho detalle){
        detalle.validarCantidad();
        detalles.add(detalle);
    }

    public EstadoDespacho getEstado() {return estado;}
    public void setEstado(EstadoDespacho estado) {this.estado = estado;}

    public void agregarDetalle(Producto producto, int cantidad){
        setDetalles(new DetalleDespacho(producto, cantidad, producto.calcularPrecio()));
    }

    public double calcularTotal(){
        double total = 0;
        for (DetalleDespacho detalle: detalles){
            total = total + detalle.calcularSubtotal();
        }
        return total;
    }

    public int calcularTotalUnidades(){
        int cantidadTotal = 0;
        for (DetalleDespacho detalle : detalles){
            cantidadTotal = cantidadTotal + detalle.getCantidad();
        }
        return cantidadTotal;
    }

    public String confirmarDespacho(){
        return "";
    }

    public String cancelarDespacho(){
        return "";
    }

}
