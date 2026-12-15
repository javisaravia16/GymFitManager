module com.gymfit.manager {
    requires javafx.controls;
    requires javafx.fxml;

    // javafx.base hace falta para que la tabla pueda leer los getters de Socio
    opens com.gymfit.manager to javafx.fxml, javafx.base;
    exports com.gymfit.manager;
}
