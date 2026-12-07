module org.duocexam.thereaderexam {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires net.synedra.validatorfx;

    opens org.duocexam.thereaderexam to javafx.fxml;
    exports org.duocexam.thereaderexam;
}