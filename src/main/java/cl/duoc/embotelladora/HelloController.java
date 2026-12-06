package cl.duoc.embotelladora;

import cl.duoc.embotelladora.Excepciones.StockInsuficienteException;
import cl.duoc.embotelladora.exception.ProductoDuplicadoException;
import cl.duoc.embotelladora.modelo.AguaEmbotellada;
import cl.duoc.embotelladora.modelo.BebidaCarbonatada;
import cl.duoc.embotelladora.modelo.BebidaNatural;
import cl.duoc.embotelladora.modelo.Producto;
import cl.duoc.embotelladora.repository.ProductoRepository;
import cl.duoc.embotelladora.service.ProductoService;
import java.io.IOException;
import java.nio.file.Path;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class HelloController {
    @FXML private StackPane contenido;
    @FXML private ScrollPane vistaRegistro;
    @FXML private VBox vistaListado;
    @FXML private VBox vistaProduccion;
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
    @FXML private Label mensajeRegistro;

    @FXML private TableView<Producto> tablaProductos;
    @FXML private Label mensajeTabla;
    @FXML private TableColumn<Producto, String> columnaCodigo;
    @FXML private TableColumn<Producto, String> columnaNombre;
    @FXML private TableColumn<Producto, String> columnaTipo;
    @FXML private TableColumn<Producto, Double> columnaPrecio;
    @FXML private TableColumn<Producto, Integer> columnaStock;
    @FXML private TableColumn<Producto, Integer> columnaVolumen;


    private final ProductoRepository repositorio = new ProductoRepository(Path.of("datos", "productos.json"));
    private final ProductoService servicio = new ProductoService(repositorio);

    @FXML
    private void initialize() {
        configurarRegistro();
        configurarListado();
    }

    @FXML
    private void abrirRegistroProducto() {
        mostrar(vistaRegistro);
    }

    @FXML
    private void abrirListadoProductos() {
        mostrar(vistaListado);
        try {
            tablaProductos.getItems().setAll(repositorio.listarProductos());
            mensajeTabla.setText("Aún no hay productos registrados.");
        } catch (IOException error) {
            tablaProductos.getItems().clear();
            mensajeTabla.setText("No se pudieron cargar los productos. " + error.getMessage());
        }
    }

    @FXML
    private void abrirProduccion() {
        mostrar(vistaProduccion);
    }

    @FXML
    private void salir() {
        Platform.exit();
    }

    private void mostrar(Node vista) {
        for (Node panel : contenido.getChildren()) {
            panel.setVisible(panel == vista);
            panel.setManaged(panel == vista);
        }
    }

    private void configurarRegistro() {
        datosCarbonatada.visibleProperty().bind(tipoProducto.valueProperty().isEqualTo("Bebida carbonatada"));
        datosNatural.visibleProperty().bind(tipoProducto.valueProperty().isEqualTo("Bebida natural"));
        datosAgua.visibleProperty().bind(tipoProducto.valueProperty().isEqualTo("Agua embotellada"));
        datosCarbonatada.managedProperty().bind(datosCarbonatada.visibleProperty());
        datosNatural.managedProperty().bind(datosNatural.visibleProperty());
        datosAgua.managedProperty().bind(datosAgua.visibleProperty());
    }


    private void configurarListado() {
        columnaCodigo.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(fila.getValue().getCodigo()));
        columnaNombre.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(fila.getValue().getNombre()));
        columnaTipo.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(nombreTipo(fila.getValue())));
        columnaPrecio.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(fila.getValue().getPrecioUnitario()));
        columnaStock.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(fila.getValue().getStock()));
        columnaVolumen.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(fila.getValue().getVolumenMl()));
    }

    @FXML
    private void registrar() {
        try {
            servicio.registrar(leerProducto());
            limpiarFormulario();
            mensajeRegistro.setText("Producto registrado.");
        } catch (IllegalArgumentException | ProductoDuplicadoException | StockInsuficienteException error) {
            mensajeRegistro.setText(error.getMessage());
        } catch (IOException error) {
            mensajeRegistro.setText("No se pudo guardar el producto. " + error.getMessage());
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

    private void limpiarFormulario() {
        codigo.clear();
        nombre.clear();
        precioUnitario.clear();
        stockInicial.clear();
        volumenMl.clear();
        nivelGasificacion.clear();
        sabor.clear();
        porcentajeFruta.clear();
        contieneConservantes.setSelected(false);
        tipoAgua.setValue(null);
        origen.clear();
        tipoProducto.setValue(null);
        tipoProducto.requestFocus();
    }

    private String nombreTipo(Producto producto) {
        if (producto instanceof BebidaCarbonatada) {
            return "Bebida carbonatada";
        }
        if (producto instanceof BebidaNatural) {
            return "Bebida natural";
        }
        if (producto instanceof AguaEmbotellada) {
            return "Agua embotellada";
        }
        return producto.getClass().getSimpleName();
    }
}
