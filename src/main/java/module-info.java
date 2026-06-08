module com.teloved {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;
    requires java.base;
    requires java.sql;

    opens com.teloved to javafx.fxml;
    opens com.teloved.controller to javafx.fxml;
    opens com.teloved.model to javafx.base;

    exports com.teloved;
    exports com.teloved.model;
    exports com.teloved.service;
    exports com.teloved.util;
    exports com.teloved.controller;
}
