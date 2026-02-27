module com.example.stoxxexchange {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    //requires java.json;
    requires jakarta.json;
    requires java.desktop;
    requires java.compiler;
    requires javafx.web; // Geändert: javax -> jakarta


    opens com.example.stoxxexchange to javafx.fxml;
    exports com.example.stoxxexchange;
}