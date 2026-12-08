package org.example;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Parent;

public class Application extends javafx.application.Application {

        @Override
        public void start(Stage primaryStage) throws Exception {
            Parent root = FXMLLoader.load(getClass().getResource("/META-INF/FXML-ek/FXMLFilmValaszto.fxml"));

            primaryStage.setTitle("Mozijegy Foglaló");
            primaryStage.setScene(new Scene(root, 1000, 650));
            primaryStage.show();
        }

        public static void main(String[] args) {
            launch(args);
        }
    }
