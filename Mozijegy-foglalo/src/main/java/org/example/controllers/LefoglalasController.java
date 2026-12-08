package org.example.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;

import java.io.IOException;

public class LefoglalasController {

    private static final int JEGY_AR = 2490;

    @FXML
    private Label JegySzam;
    @FXML
    private Label JegySzam1;

    @FXML
    private Label JegySzam2;

    /** A teremképernyőtől kapott állapot (vetítés + székek), a "Vissza" gomb ezt adja vissza. */
    private FoglalasAllapot allapot;

    public void adatAtadas(FoglalasAllapot allapot) {
        this.allapot = allapot;
        int jegyekSzama = allapot.getSzekekSzama();

        JegySzam1.setText(jegyekSzama + " db");
        JegySzam2.setText(jegyekSzama + " x " + JEGY_AR + " Ft");
        JegySzam.setText(" " + (jegyekSzama * JEGY_AR) + " Ft");
    }

    /** "Vissza": ugyanahhoz a teremhez tér vissza, ugyanazokkal a bekattintott székekkel. */
    @FXML
    void VisszaGomb(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(filmValasztoController.teremFxml(allapot.getVetites())));
        Parent teremNezet = loader.load();

        Probe_controller teremController = loader.getController();
        teremController.allapotVisszaallitasa(allapot);

        JegySzam.getScene().setRoot(teremNezet);
    }

}
