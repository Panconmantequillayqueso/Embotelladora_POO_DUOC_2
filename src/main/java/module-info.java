module cl.duoc.embotelladora {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;

    opens cl.duoc.embotelladora to javafx.fxml;
    exports cl.duoc.embotelladora;
}