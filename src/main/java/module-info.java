module cl.duoc.embotelladora {
    requires javafx.controls;
    requires javafx.fxml;


    requires java.sql;

    opens cl.duoc.embotelladora to javafx.fxml;
    exports cl.duoc.embotelladora;
}