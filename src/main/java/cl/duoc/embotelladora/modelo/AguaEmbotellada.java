package cl.duoc.embotelladora.modelo;

public class AguaEmbotellada extends Producto{
    private String tipoAgua;
    private String Origen;

    public AguaEmbotellada(String codigo, String nombre, double precioUnitario, int stock, int volumenMl, String origen, String tipoAgua) {
        super(codigo, nombre, precioUnitario, stock, volumenMl);
        this.setOrigen(origen);
        this.setTipoAgua(tipoAgua);
    }

    public String getTipoAgua() {
        return tipoAgua;
    }
    public void setTipoAgua(String tipoAgua) {
        this.tipoAgua = tipoAgua;
    }

    public String getOrigen() {
        return Origen;
    }
    public void setOrigen(String origen) {
        Origen = origen;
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
