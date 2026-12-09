package org.example.controllers;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.example.Backend;
import org.example.Discount;
import org.example.model.Booking;
import org.example.model.Ticket;
import org.example.repository.BookingRepository;

import java.io.IOException;
import java.security.SecureRandom;

public class LefoglalasController {

    private static final int JEGY_AR = 2490;
    private static final String KOD_KARAKTEREK = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    @FXML
    private Label JegySzam;
    @FXML
    private Label JegySzam1;

    @FXML
    private Label JegySzam2;

    @FXML
    private TextField nevMezo;
    @FXML
    private TextField emailMezo;
    @FXML
    private TextField telefonMezo;
    @FXML
    private ComboBox<String> fizetesiModBox;

    /** A teremképernyőtől kapott állapot (vetítés + székek), a "Vissza" gomb ezt adja vissza. */
    private FoglalasAllapot allapot;

    @FXML
    public void initialize() {
        fizetesiModBox.setItems(FXCollections.observableArrayList("Bankkártya", "Készpénz", "Átutalás"));
    }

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

        NagyteremController teremController = loader.getController();
        teremController.allapotVisszaallitasa(allapot);

        JegySzam.getScene().setRoot(teremNezet);
    }

    /**
     * "Mentés": elmenti a foglalást a jegyekkel az adatbázisba, majd visszalép a kezdőoldalra (filmválasztó).
     */
    @FXML
    void MentesGomb(ActionEvent event) throws IOException {
        foglalasMentese();

        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Sikeres lefoglalás!", ButtonType.OK);
        alert.setTitle("Mozijegy Foglaló");
        alert.setHeaderText(null);
        alert.showAndWait();

        Parent kezdooldal = FXMLLoader.load(getClass().getResource("/META-INF/FXML-ek/FXMLFilmValaszto.fxml"));
        JegySzam.getScene().setRoot(kezdooldal);
    }

    /**
     * Elmenti a foglalást és a jegyeit.
     *
     * @return a foglalási kód
     */
    private String foglalasMentese() {
        BookingRepository foglalasok = Backend.get(BookingRepository.class);

        String kod;
        do {
            kod = ujKod();
        } while (foglalasok.findByCode(kod).isPresent());

        Booking foglalas = new Booking(kod, allapot.getVetites(),
                nevMezo.getText().trim(), emailMezo.getText().trim(), telefonMezo.getText().trim(),
                fizetesiModBox.getValue(), Discount.none, allapot.getSzekekSzama() * JEGY_AR);
        for (FoglalasAllapot.Szek szek : allapot.getSzekek()) {
            foglalas.addTicket(new Ticket(allapot.getVetites(), szek.sor() + 1, szek.oszlop() + 1, JEGY_AR));
        }
        foglalasok.save(foglalas);
        return kod;
    }

    private static String ujKod() {
        SecureRandom random = new SecureRandom();
        StringBuilder kod = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            kod.append(KOD_KARAKTEREK.charAt(random.nextInt(KOD_KARAKTEREK.length())));
        }
        return kod.toString();
    }

    private void hibaUzenet(String uzenet) {
        Alert alert = new Alert(Alert.AlertType.WARNING, uzenet, ButtonType.OK);
        alert.setTitle("Figyelmeztetés");
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
