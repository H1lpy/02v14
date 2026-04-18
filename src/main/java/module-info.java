module ru.demo.sessia14 {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.hibernate.orm.core;
    requires jakarta.persistence;
    requires java.desktop;
    requires java.naming;

    opens ru.demo.sessia14 to javafx.fxml;
    exports ru.demo.sessia14;
    opens ru.demo.sessia14.model to org.hibernate.orm.core, javafx.base;
}