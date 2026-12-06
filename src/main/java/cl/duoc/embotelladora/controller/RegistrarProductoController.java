package cl.duoc.embotelladora.controller;

import cl.duoc.embotelladora.Excepciones.ProductoDuplicadoException;
import cl.duoc.embotelladora.Excepciones.StockInsuficienteException;
import cl.duoc.embotelladora.modelo.AguaEmbotellada;
import cl.duoc.embotelladora.modelo.BebidaCarbonatada;
import cl.duoc.embotelladora.modelo.BebidaNatural;
import cl.duoc.embotelladora.modelo.Producto;
import cl.duoc.embotelladora.repository.ProductoRepository;
import cl.duoc.embotelladora.service.ProductoService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.nio.file.Path;

public class RegistrarProductoController {
    @FXML private ComboBox<String> tipoProducto;
    @FXML private TextField codigo;
    @FXML private TextField nombre;
    @FXML private TextField precioUnitario;
    @FXML private TextField stockInicial;
    @FXML private TextField volumenMl;
    @FXML private VBox datosCarbonatada;
    @FXML private VBox datosNatural;
    @FXML private VBox datosAgua;
    @FXML private TextField nivelGasificacion;
    @FXML private TextField sabor;
    @FXML private TextField porcentajeFruta;
    @FXML private CheckBox contieneConservantes;
    @FXML private ComboBox<String> tipoAgua;
    @FXML private TextField origen;

    private static final ProductoService servicio =
            new ProductoService(new ProductoRepository(Path.of("datos", "productos.json")));

    @FXML
    private void initialize() {
        datosCarbonatada.visibleProperty().bind(tipoProducto.valueProperty().isEqualTo("Bebida carbonatada"));
        datosNatural.visibleProperty().bind(tipoProducto.valueProperty().isEqualTo("Bebida natural"));
        datosAgua.visibleProperty().bind(tipoProducto.valueProperty().isEqualTo("Agua embotellada"));
        datosCarbonatada.managedProperty().bind(datosCarbonatada.visibleProperty());
        datosNatural.managedProperty().bind(datosNatural.visibleProperty());
        datosAgua.managedProperty().bind(datosAgua.visibleProperty());
    }

    @FXML
    private void registrar() {
        try {
            servicio.registrar(leerProducto());
            mostrar(Alert.AlertType.INFORMATION, "Producto registrado.");
            codigo.getScene().getWindow().hide();
        } catch (IllegalArgumentException | ProductoDuplicadoException | StockInsuficienteException error) {
            mostrar(Alert.AlertType.WARNING, error.getMessage());
        } catch (IOException error) {
            mostrar(Alert.AlertType.ERROR, "No se pudo guardar el producto. " + error.getMessage());
        }
    }

    private Producto leerProducto() {
        String tipo = tipoProducto.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona un tipo de producto.");
        }
        String codigoProducto = requerido(codigo, "el código");
        String nombreProducto = requerido(nombre, "el nombre");
        double precio = decimal(precioUnitario, "el precio unitario");
        int stock = entero(stockInicial, "el stock inicial");
        int volumen = entero(volumenMl, "el volumen");
        switch (tipo) {
            case "Bebida carbonatada":
                return new BebidaCarbonatada(codigoProducto, nombreProducto, precio, stock, volumen,
                        decimal(nivelGasificacion, "el nivel de gasificación"), requerido(sabor, "el sabor"));
            case "Bebida natural":
                double fruta = decimal(porcentajeFruta, "el porcentaje de fruta");
                if (fruta < 0 || fruta > 100) {
                    throw new IllegalArgumentException("El porcentaje de fruta debe estar entre 0 y 100.");
                }
                return new BebidaNatural(codigoProducto, nombreProducto, precio, stock, volumen,
                        fruta, contieneConservantes.isSelected());
            case "Agua embotellada":
                String agua = tipoAgua.getValue();
                if (agua == null) {
                    throw new IllegalArgumentException("Selecciona un tipo de agua.");
                }
                return new AguaEmbotellada(codigoProducto, nombreProducto, precio, stock, volumen,
                        requerido(origen, "el origen"), agua);
            default:
                throw new IllegalArgumentException("Selecciona un tipo de producto válido.");
        }
    }

    private String requerido(TextField campo, String nombreCampo) {
        String valor = campo.getText().trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("Ingresa " + nombreCampo + ".");
        }
        return valor;
    }

    private double decimal(TextField campo, String nombreCampo) {
        try {
            double valor = Double.parseDouble(requerido(campo, nombreCampo).replace(',', '.'));
            if (Double.isFinite(valor)) {
                return valor;
            }
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Ingresa un número válido para " + nombreCampo + ".");
        }
        throw new IllegalArgumentException("Ingresa un número válido para " + nombreCampo + ".");
    }

    private int entero(TextField campo, String nombreCampo) {
        try {
            return Integer.parseInt(requerido(campo, nombreCampo));
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Ingresa un número entero para " + nombreCampo + ".");
        }
    }

    private void mostrar(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje);
        alerta.initOwner(codigo.getScene().getWindow());
        alerta.showAndWait();
    }
}
