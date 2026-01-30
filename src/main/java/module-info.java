module com.example.stoxxexchange {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    //requires java.json;
    requires jakarta.json; // Geändert: javax -> jakarta


    opens com.example.stoxxexchange to javafx.fxml;
    exports com.example.stoxxexchange;
}