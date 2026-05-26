module com.iescamp.ppva_fx {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;
    requires java.sql;

    opens com.iescamp.ppva_fx to javafx.fxml;
    exports com.iescamp.ppva_fx;

    opens usuarios to javafx.base, javafx.fxml;
    exports usuarios;

    opens DAO to javafx.base, javafx.fxml;
    exports DAO;
}