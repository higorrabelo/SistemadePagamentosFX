module com.example {
    requires javafx.controls;
    requires javafx.fxml;
    requires jakarta.persistence;
    requires org.hibernate.orm.core;
    requires java.sql;
    requires javafx.web;

    opens com.Controllers to javafx.fxml;
    opens com.Models to javafx.base, org.hibernate.orm.core;

    exports com.Controllers;
    exports com.Models;
}