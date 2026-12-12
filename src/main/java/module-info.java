module org.duocexam.thereaderexam {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires net.synedra.validatorfx;
    requires java.sql;
    requires mysql.connector.j;

    opens org.duocexam.thereaderexam to javafx.fxml;
    opens org.duocexam.thereaderexam.controller to javafx.fxml;

    exports org.duocexam.thereaderexam;
    exports org.duocexam.thereaderexam.controller;
}