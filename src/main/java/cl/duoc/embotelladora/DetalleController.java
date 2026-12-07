package cl.duoc.embotelladora;

import cl.duoc.embotelladora.modelo.Despacho;
import cl.duoc.embotelladora.modelo.DetalleDespacho;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

public class DetalleController {
    @FXML private Label encabezado;
    @FXML private TableView<DetalleDespacho> tabla;
    @FXML private TableColumn<DetalleDespacho, String> producto;
    @FXML private TableColumn<DetalleDespacho, Integer> cantidad;
    @FXML private TableColumn<DetalleDespacho, Double> precio, subtotal;

    @FXML private void initialize() {
        producto.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getProducto().getNombre()));
        cantidad.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getCantidad()));
        precio.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getPrecioUnitario()));
        subtotal.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().calcularSubtotal()));
    }

    public void mostrar(Despacho despacho) {
        encabezado.setText(despacho.getNumeroDespacho() + " · " + despacho.getCliente().getNombre()
                + " · " + despacho.getEstado() + " · Total: " + despacho.calcularTotal());
        tabla.getItems().setAll(despacho.getDetalles());
    }

    @FXML private void cerrar() {
        ((Stage) tabla.getScene().getWindow()).close();
    }
}
