module com.example.stoxxexchange {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.stoxxexchange to javafx.fxml;
    exports com.example.stoxxexchange;
}