module cl.duoc.andes {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens cl.duoc.andes.controller to javafx.fxml;
    opens cl.duoc.andes.model to javafx.base, javafx.fxml;
    opens cl.duoc.andes to javafx.graphics, javafx.fxml;

    exports cl.duoc.andes;
    exports cl.duoc.andes.model;
    exports cl.duoc.andes.controller;
}
