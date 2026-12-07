module org.duocexam.thereaderexam {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires net.synedra.validatorfx;
    requires java.sql;

    opens org.duocexam.thereaderexam to javafx.fxml;

    exports org.duocexam.thereaderexam;
    exports org.duocexam.thereaderexam.controller;
    exports org.duocexam.thereaderexam.model;
}