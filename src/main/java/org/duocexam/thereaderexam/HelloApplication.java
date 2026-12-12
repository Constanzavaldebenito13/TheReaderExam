package org.duocexam.thereaderexam;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

import org.duocexam.thereaderexam.controller.MainController;
import org.duocexam.thereaderexam.dao.MySQLClienteDAO;
import org.duocexam.thereaderexam.dao.MySQLLibroDAO;
import org.duocexam.thereaderexam.dao.MySQLVentaDAO;
import org.duocexam.thereaderexam.repository.LibreriaRepository;

import java.io.IOException;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        LibreriaRepository repository = new LibreriaRepository(
                new MySQLLibroDAO(),
                new MySQLClienteDAO(),
                new MySQLVentaDAO()
        );

        FXMLLoader loader = new FXMLLoader(
                HelloApplication.class.getResource("main-view.fxml"));

        loader.setControllerFactory(
                clase -> new MainController(repository));

        Rectangle2D pantalla = Screen.getPrimary().getVisualBounds();

        double ancho = Math.min(1160, pantalla.getWidth() - 40);
        double alto = Math.min(780, pantalla.getHeight() - 40);

        Scene scene = new Scene(loader.load());

        stage.setTitle("The Reader - Librería");
        stage.setScene(scene);
        stage.setWidth(ancho);
        stage.setHeight(alto);
        stage.setMinWidth(Math.min(800, ancho));
        stage.setMinHeight(Math.min(480, alto));
        stage.setResizable(true);
        stage.show();
        stage.centerOnScreen();
    }
}
