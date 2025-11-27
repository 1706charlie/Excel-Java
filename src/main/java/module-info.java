module excel {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.controlsfx.controls;
    requires component.inspector.fx;
    requires org.testng;
    requires org.junit.jupiter.api;
    requires org.slf4j;
    requires java.desktop;

    exports excel;
    exports excel.model.interpreter;
    exports excel.model.exception;
    opens excel to javafx.fxml;
    exports excel.model;
    exports excel.model.manager;
}