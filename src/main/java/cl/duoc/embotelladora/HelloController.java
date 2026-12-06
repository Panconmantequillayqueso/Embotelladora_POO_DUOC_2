package cl.duoc.embotelladora;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloController {
    @FXML
    private void abrirRegistroProducto(ActionEvent event) {
        abrirVentana(event, "registrar-producto-view.fxml", "Registrar producto");
    }

    @FXML
    private void abrirListadoProductos(ActionEvent event) {
        abrirVentana(event, "listar-productos-view.fxml", "Listar productos");
    }

    private void abrirVentana(ActionEvent event, String recurso, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(recurso));
            Stage ventana = new Stage();
            ventana.initOwner(((Node) event.getSource()).getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setTitle(titulo);
            ventana.setScene(new Scene(loader.load()));
            ventana.show();
        } catch (IOException error) {
            new Alert(Alert.AlertType.ERROR, "No se pudo abrir la ventana: " + titulo + ".").showAndWait();
        }
    }
}
