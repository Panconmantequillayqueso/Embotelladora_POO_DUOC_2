package cl.duoc.embotelladora.modelo;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;

public class AguaEmbotellada extends Producto{
    private String tipoAgua;
    @SerializedName(value = "origen", alternate = "Origen")
    private String origen;

    public AguaEmbotellada(String codigo, String nombre, double precioUnitario, int stock, int volumenMl, String origen, String tipoAgua) {
        super(codigo, nombre, precioUnitario, stock, volumenMl);
        this.setOrigen(origen);
        this.setTipoAgua(tipoAgua);
    }

    public String getTipoAgua() {return tipoAgua;}
    public void setTipoAgua(String tipoAgua) {
        ArrayList<String> tiposValidos = new ArrayList<>();
        tiposValidos.add("purificada");
        tiposValidos.add("mineral");
        tiposValidos.add("saborizada");

        if (tipoAgua == null || tipoAgua.trim().isEmpty()){
            throw new IllegalArgumentException("El tipo de agua no puede estar vacio.");
        }else if(tiposValidos.contains(tipoAgua.toLowerCase().trim())){
            this.tipoAgua = tipoAgua.trim().toLowerCase();
        }else{
            throw new IllegalArgumentException("El tipo de agua debe ser de la lista de permitidos.");
        }
    }

    public String getOrigen() {return origen;}
    public void setOrigen(String origen) {
        this.origen = origen;}

    @Override
    public double calcularPrecio() {
        double precio = 0;
        if (tipoAgua.equals("purificada")){
            precio = precioUnitario;
        }else if(tipoAgua.equals("mineral")){
            precio =  precioUnitario * 1.2;
        }else if(tipoAgua.equals("saborizada")){
            precio = precioUnitario * 1.5;
        }
        return precio;
    }



    @Override
    public String obtenerDescripcion() {return "";}
}
