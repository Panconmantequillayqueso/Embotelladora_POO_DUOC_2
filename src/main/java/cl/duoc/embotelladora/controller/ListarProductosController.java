package cl.duoc.embotelladora.controller;

import cl.duoc.embotelladora.modelo.AguaEmbotellada;
import cl.duoc.embotelladora.modelo.BebidaCarbonatada;
import cl.duoc.embotelladora.modelo.BebidaNatural;
import cl.duoc.embotelladora.modelo.Producto;
import cl.duoc.embotelladora.repository.ProductoRepository;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.io.IOException;
import java.nio.file.Path;

public class ListarProductosController {
    @FXML private TableView<Producto> tablaProductos;
    @FXML private Label mensajeTabla;
    @FXML private TableColumn<Producto, String> columnaCodigo;
    @FXML private TableColumn<Producto, String> columnaNombre;
    @FXML private TableColumn<Producto, String> columnaTipo;
    @FXML private TableColumn<Producto, Double> columnaPrecio;
    @FXML private TableColumn<Producto, Integer> columnaStock;
    @FXML private TableColumn<Producto, Integer> columnaVolumen;

    @FXML
    private void initialize() {
        columnaCodigo.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(fila.getValue().getCodigo()));
        columnaNombre.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(fila.getValue().getNombre()));
        columnaTipo.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(nombreTipo(fila.getValue())));
        columnaPrecio.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(fila.getValue().getPrecioUnitario()));
        columnaStock.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(fila.getValue().getStock()));
        columnaVolumen.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(fila.getValue().getVolumenMl()));

        ProductoRepository repositorio = new ProductoRepository(Path.of("datos", "productos.json"));
        try {
            tablaProductos.getItems().setAll(repositorio.listarProductos());
        } catch (IOException error) {
            mensajeTabla.setText("No se pudieron cargar los productos. " + error.getMessage());
        }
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
