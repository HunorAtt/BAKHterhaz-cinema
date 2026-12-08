package org.example.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.Button;
import javafx.scene.Parent;
import org.example.model.Screening;

import java.io.IOException;
import java.time.format.DateTimeFormatter;

public  class Probe_controller {

        public int lefoglaltSzekekSzama = 0;

        @FXML
        private Label pontok;

        @FXML
        private Label filmCimLabel;

        @FXML
        private Label idopontLabel;

        @FXML
        private ImageView filmPoszterImageView;

        private Screening vetites;

    /**
     * Átveszi a kiválasztott vetítést, és kitölti vele a képernyő fejlécét:
     * a film címét, a vetítés időpontját és a film posztert.
     *
     * @param vetites a kiválasztott vetítés
     */
    public void vetitesBeallitasa(Screening vetites) {
        this.vetites = vetites;
        filmCimLabel.setText(vetites.getMovie().getTitle());
        idopontLabel.setText(vetites.getStartTime().format(DateTimeFormatter.ofPattern("yyyy. MM. dd. HH:mm")));        filmPoszterImageView.setImage(new Image(
                getClass().getResource("/META-INF/kepek/" + vetites.getMovie().getPosterFile()).toExternalForm()));
    }


    @FXML
    void LefoglaltniAHelyet(ActionEvent event) throws IOException {
       FXMLLoader loader = new FXMLLoader(getClass().getResource("/META-INF/FXML-ek/Lefoglalas.fxml"));

        Parent ujNezet = loader.load();

        LefoglalasController masikController = loader.getController();

        masikController.adatAtadas(lefoglaltSzekekSzama);

        pontok.getScene().setRoot(ujNezet);

    }

        @FXML
        void SzekLefoglalas(ActionEvent event) {

            Button melyikGomb = (Button) event.getSource();
            ImageView aktualisSzek = (ImageView) melyikGomb.getGraphic();
            if (aktualisSzek.getEffect() == null)
            {
                ColorAdjust foglalt = new ColorAdjust();
                foglalt.setHue(-0.69);
                foglalt.setBrightness(0.21);
                foglalt.setSaturation(0.47);
                aktualisSzek.setEffect(foglalt);
                lefoglaltSzekekSzama++;
                pontok.setText(" "+lefoglaltSzekekSzama);
            }
            else {
                aktualisSzek.setEffect(null);
                lefoglaltSzekekSzama--;
                pontok.setText(" "+lefoglaltSzekekSzama);


            }



        }

}
