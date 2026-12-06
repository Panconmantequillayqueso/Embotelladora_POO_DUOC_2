package cl.duoc.embotelladora.modelo;

public class BebidaNatural extends Producto{
    private double porcentajeFruta;
    private boolean contieneConservantes;

    public BebidaNatural(String codigo, String nombre, double precioUnitario, int stock, int volumenMl, double porcentajeFruta, boolean contieneConservantes) {
        super(codigo, nombre, precioUnitario, stock, volumenMl);
        this.setPorcentajeFruta(porcentajeFruta);
        this.setContieneConservantes(contieneConservantes);
    }

    public double getPorcentajeFruta() {return porcentajeFruta;}
    public void setPorcentajeFruta(double porcentajeFruta) {this.porcentajeFruta = porcentajeFruta;}

    public boolean isContieneConservantes() {return contieneConservantes;}
    public void setContieneConservantes(boolean contieneConservantes) {this.contieneConservantes = contieneConservantes;}

    @Override
    public double calcularPrecio() {
        double recargoFruta = (precioUnitario * porcentajeFruta)/100;
        return precioUnitario + recargoFruta;
    }

    @Override
    public String obtenerDescripcion() {
        return "";
    }
}
