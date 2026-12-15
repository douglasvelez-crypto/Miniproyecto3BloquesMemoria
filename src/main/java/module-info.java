module com.example.miniproyecto3bloquesmemoria {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.miniproyecto3bloquesmemoria to javafx.fxml;
    exports com.example.miniproyecto3bloquesmemoria;
}