/**
 * The social network: domain, repositories, services and the JavaFX interface.
 */
module ro.ubb.map.retea {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;

    exports ro.ubb.map.retea;
    // the FXML loader creates the controllers and sets their @FXML fields by reflection
    opens ro.ubb.map.retea.gui to javafx.fxml;
}
