module cl.duoc.embotelladora {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;

    opens cl.duoc.embotelladora.controller to javafx.fxml;
    opens cl.duoc.embotelladora.modelo to com.google.gson;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;
    requires java.sql;

    opens cl.duoc.embotelladora to javafx.fxml;
    exports cl.duoc.embotelladora;
}