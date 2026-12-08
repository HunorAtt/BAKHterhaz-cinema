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

            // Második ablak indítása
            Parent masikRoot = FXMLLoader.load(getClass().getResource("/META-INF/FXML-ek/FXMLAdminFelulet.fxml"));
            Stage masikStage = new Stage();
            masikStage.setTitle("Admin felület");
            masikStage.setScene(new Scene(masikRoot, 1000, 600));
            masikStage.show();
        }

        /**
         * Az ablak megjelenése előtt elindítja a backendet (adatbázis, kezdőadatok).
         */
        @Override
        public void init() {
            Backend.start();
        }

        /**
         * Az ablak bezárásakor leállítja a backendet és lezárja az adatbázist.
         */
        @Override
        public void stop() {
            Backend.stop();
        }

        public static void main(String[] args) {
            launch(args);
        }
    }
