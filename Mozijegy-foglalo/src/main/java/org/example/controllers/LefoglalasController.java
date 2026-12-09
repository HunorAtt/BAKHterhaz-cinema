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
import org.example.repository.TicketRepository;
import org.example.service.AgeRatingValidator;
import org.example.service.BookingCodeGenerator;
import org.example.service.BookingValidator;
import org.example.service.CustomerValidator;
import org.example.service.PricingService;

import java.io.IOException;
import java.util.List;

public class LefoglalasController {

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

    private final PricingService pricingService = new PricingService();
    private final CustomerValidator customerValidator = new CustomerValidator();
    private final BookingValidator bookingValidator = new BookingValidator();
    private final AgeRatingValidator ageRatingValidator = new AgeRatingValidator();
    private final BookingCodeGenerator codeGenerator = new BookingCodeGenerator();

    /** A teremképernyőtől kapott állapot (vetítés + székek), a "Vissza" gomb ezt adja vissza. */
    private FoglalasAllapot allapot;
    private Discount kivalasztottKedvezmeny = Discount.none;

    @FXML
    public void initialize() {
        fizetesiModBox.setItems(FXCollections.observableArrayList("Bankkártya", "Készpénz", "Átutalás"));
    }

    public void adatAtadas(FoglalasAllapot allapot) {
        this.allapot = allapot;
        arOsszesitesFrissitese();
    }

    private void arOsszesitesFrissitese() {
        int jegyekSzama = allapot.getSzekekSzama();
        int egysegar = pricingService.calculateUnitPrice(kivalasztottKedvezmeny);
        int vegosszeg = pricingService.calculateTotalPrice(jegyekSzama, kivalasztottKedvezmeny);

        JegySzam1.setText(jegyekSzama + " db");
        JegySzam2.setText(jegyekSzama + " x " + egysegar + " Ft");
        JegySzam.setText(" " + vegosszeg + " Ft");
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
     * "Mentés": validálja az adatokat, elmenti a foglalást a jegyekkel az adatbázisba,
     * majd visszalép a kezdőoldalra (filmválasztó).
     */
    @FXML
    void MentesGomb(ActionEvent event) throws IOException {
        String nev = nevMezo.getText();
        String email = emailMezo.getText();
        String telefon = telefonMezo.getText();
        String fizetesiMod = fizetesiModBox.getValue();

        try {
            // 1. Ügyfél és fizetési mód validáció
            customerValidator.validateBookingForm(nev, email, telefon, fizetesiMod);

            // 2. Korhatár és kedvezmény összhangjának ellenőrzése
            ageRatingValidator.validate(allapot.getVetites().getMovie(), kivalasztottKedvezmeny);

            // 3. Vetítés időpont, székszám és dupla foglalás ellenőrzése mentés előtt
            List<Ticket> meglevoJegyek = Backend.get(TicketRepository.class)
                    .findByScreeningId(allapot.getVetites().getId());
            bookingValidator.validateBooking(allapot.getVetites(), allapot.getSzekek(), meglevoJegyek);

            // 4. Mentés egyedi foglalási kóddal
            String kod = foglalasMentese(nev.trim(), email.trim(), telefon.trim(), fizetesiMod);

            Alert alert = new Alert(Alert.AlertType.INFORMATION,
                    "Sikeres lefoglalás!\nFoglalási kód: " + kod, ButtonType.OK);
            alert.setTitle("Mozijegy Foglaló");
            alert.setHeaderText(null);
            alert.showAndWait();

            Parent kezdooldal = FXMLLoader.load(getClass().getResource("/META-INF/FXML-ek/FXMLFilmValaszto.fxml"));
            JegySzam.getScene().setRoot(kezdooldal);

        } catch (IllegalArgumentException | IllegalStateException e) {
            Alert alert = new Alert(Alert.AlertType.WARNING, e.getMessage(), ButtonType.OK);
            alert.setTitle("Hibás vagy hiányos adatok");
            alert.setHeaderText(null);
            alert.showAndWait();
        }
    }

    private String foglalasMentese(String nev, String email, String telefon, String fizetesiMod) {
        BookingRepository foglalasok = Backend.get(BookingRepository.class);

        String kod = codeGenerator.generateUnique(k -> foglalasok.findByCode(k).isPresent());
        int egysegar = pricingService.calculateUnitPrice(kivalasztottKedvezmeny);
        int vegosszeg = pricingService.calculateTotalPrice(allapot.getSzekekSzama(), kivalasztottKedvezmeny);

        Booking foglalas = new Booking(
                kod,
                allapot.getVetites(),
                nev,
                email,
                telefon,
                fizetesiMod,
                kivalasztottKedvezmeny,
                vegosszeg
        );

        for (FoglalasAllapot.Szek szek : allapot.getSzekek()) {
            foglalas.addTicket(new Ticket(allapot.getVetites(), szek.sor() + 1, szek.oszlop() + 1, egysegar));
        }

        foglalasok.save(foglalas);
        return kod;
    }
}