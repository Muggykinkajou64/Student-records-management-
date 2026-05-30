module com.student.management {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.dlsc.formsfx;
    requires org.postgresql.jdbc;
    requires io.github.cdimascio.dotenv.java;

    opens com.student.management to javafx.fxml;
    exports com.student.management;
}