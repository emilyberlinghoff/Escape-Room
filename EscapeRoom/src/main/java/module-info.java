module gp2212.escaperoom {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.almasb.fxgl.all;
    requires com.google.gson;
    requires java.desktop;

    opens gp2212.escaperoom to javafx.fxml;
    exports gp2212.escaperoom;
}