package org.example.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import org.example.Backend;
import org.example.model.Screening;
import org.example.model.Ticket;
import org.example.repository.TicketRepository;
import org.example.service.BookingValidator;
import org.example.service.RoomOccupancyService;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * A nagy és a kis terem képernyőjének kontrollere (helyfoglalás).
 */
public class NagyteremController {

    @FXML
    private Label pontok;

    @FXML
    private Label filmCimLabel;

    @FXML
    private Label idopontLabel;

    @FXML
    private ImageView filmPoszterImageView;

    /** A székeket tartalmazó sorok szülője (soronként egy HBox). */
    @FXML
    private VBox szekSorok;

    private Screening vetites;

    private final BookingValidator bookingValidator = new BookingValidator();

    private final RoomOccupancyService occupancyService = new RoomOccupancyService();

    /** A bekattintott székek (sor, oszlop) a kattintás sorrendjében. */
    private final Set<FoglalasAllapot.Szek> kivalasztottSzekek = new LinkedHashSet<>();

    /** Az adatbázisban már foglalt székek ennél a vetítésnél (szürkék, nem kattinthatók). */
    private final Set<FoglalasAllapot.Szek> foglaltSzekek = new LinkedHashSet<>();

    /**
     * Átveszi a kiválasztott vetítést, és kitölti vele a képernyő fejlécét:
     * a film címét, a vetítés időpontját és a film posztert, majd szürkére színezi
     * a vetítésre már foglalt székeket.
     *
     * @param vetites a kiválasztott vetítés
     */
    public void vetitesBeallitasa(Screening vetites) {
        this.vetites = vetites;
        filmCimLabel.setText(vetites.getMovie().getTitle());
        idopontLabel.setText(vetites.getStartTime().format(DateTimeFormatter.ofPattern("yyyy. MM. dd. HH:mm")));
        filmPoszterImageView.setImage(new Image(
                getClass().getResource("/META-INF/kepek/" + vetites.getMovie().getPosterFile()).toExternalForm()));
        foglaltSzekekBetoltese();
    }

    /** Lekéri az adatbázisból a vetítés eladott jegyeit, és szürkére állítja a hozzájuk tartozó székeket. */
    private void foglaltSzekekBetoltese() {
        foglaltSzekek.clear();
        List<Ticket> eladottJegyek = Backend.get(TicketRepository.class).findByScreeningId(vetites.getId());

        for (Ticket jegy : eladottJegyek) {
            FoglalasAllapot.Szek szek = new FoglalasAllapot.Szek(jegy.getRowNo() - 1, jegy.getSeatNo() - 1);
            Button gomb = szekGombja(szek);
            if (gomb == null) {
                continue;
            }
            foglaltSzekek.add(szek);
            szurkereAllit((ImageView) gomb.getGraphic());
            gomb.setMouseTransparent(true);
            gomb.setFocusTraversable(false);
        }

        try {
            int szabad = occupancyService.calculateAvailableSeats(vetites, eladottJegyek);
            double telitettseg = occupancyService.calculateOccupancyPercentage(vetites, eladottJegyek);
            String alapIdopont = vetites.getStartTime().format(DateTimeFormatter.ofPattern("yyyy. MM. dd. HH:mm"));
            idopontLabel.setText(alapIdopont + " (" + szabad + " szabad, " + telitettseg + "%)");
        } catch (IllegalArgumentException | IllegalStateException e) {
            // Ha a terem adatai hiányosak, az alap időpont marad látható
        }
    }

    /**
     * Visszaállítja a korábban elmentett állapotot: a vetítést és a bekattintott székeket.
     * A "Vissza" gomb használja a foglalási űrlapról.
     *
     * @param allapot a mentett állapot
     */
    public void allapotVisszaallitasa(FoglalasAllapot allapot) {
        vetitesBeallitasa(allapot.getVetites());
        kivalasztottSzekek.clear();
        for (FoglalasAllapot.Szek szek : allapot.getSzekek()) {
            Button gomb = szekGombja(szek);
            if (gomb != null && !foglaltSzekek.contains(szek)) {
                kijeloltreAllit((ImageView) gomb.getGraphic());
                kivalasztottSzekek.add(szek);
            }
        }
        szamlaloFrissitese();
    }

    /** "Tovább": átlép a foglalási űrlapra, és magával viszi a vetítést és a székeket. */
    @FXML
    void LefoglaltniAHelyet(ActionEvent event) throws IOException {
        try {
            List<Ticket> aktualisJegyek = Backend.get(TicketRepository.class).findByScreeningId(vetites.getId());
            bookingValidator.validateBooking(vetites, kivalasztottSzekek, aktualisJegyek);
        } catch (IllegalArgumentException e) {
            hibaUzenet(e.getMessage());
            foglaltSzekekBetoltese(); // Frissíti a nézetet, ha időközben foglalt lett egy szék
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/META-INF/FXML-ek/Lefoglalas.fxml"));
        Parent ujNezet = loader.load();

        LefoglalasController masikController = loader.getController();
        masikController.adatAtadas(new FoglalasAllapot(vetites, kivalasztottSzekek));

        pontok.getScene().setRoot(ujNezet);
    }

    /** "Vissza": visszalép a filmválasztóhoz. */
    @FXML
    void VisszaGomb(ActionEvent event) throws IOException {
        Parent filmValaszto = FXMLLoader.load(getClass().getResource("/META-INF/FXML-ek/FXMLFilmValaszto.fxml"));
        pontok.getScene().setRoot(filmValaszto);
    }

    @FXML
    void SzekLefoglalas(ActionEvent event) {
        Button melyikGomb = (Button) event.getSource();
        ImageView aktualisSzek = (ImageView) melyikGomb.getGraphic();
        FoglalasAllapot.Szek szek = szekHelye(melyikGomb);

        if (foglaltSzekek.contains(szek)) {
            return;
        }
        if (aktualisSzek.getEffect() == null) {
            if (kivalasztottSzekek.size() >= BookingValidator.MAX_SEATS_PER_BOOKING) {
                hibaUzenet("Egyszerre legfeljebb " + BookingValidator.MAX_SEATS_PER_BOOKING + " szék jelölhető ki.");
                return;
            }
            kijeloltreAllit(aktualisSzek);
            kivalasztottSzekek.add(szek);
        } else {
            aktualisSzek.setEffect(null);
            kivalasztottSzekek.remove(szek);
        }
        szamlaloFrissitese();
    }

    private void szamlaloFrissitese() {
        pontok.setText(" " + kivalasztottSzekek.size());
    }

    private static void kijeloltreAllit(ImageView szekKep) {
        ColorAdjust foglalt = new ColorAdjust();
        foglalt.setHue(-0.69);
        foglalt.setBrightness(0.21);
        foglalt.setSaturation(0.47);
        szekKep.setEffect(foglalt);
    }

    private static void szurkereAllit(ImageView szekKep) {
        ColorAdjust szurke = new ColorAdjust();
        szurke.setSaturation(-1.0);
        szurke.setBrightness(0.2);
        szekKep.setEffect(szurke);
    }

    /** A gomb helye a teremben: a sor sorszáma a sorok között, az oszlop a sor gombjai között. */
    private FoglalasAllapot.Szek szekHelye(Button gomb) {
        Pane sor = (Pane) gomb.getParent();
        int sorIndex = szekSorok.getChildren().indexOf(sor);
        int oszlopIndex = szekGombok(sor).indexOf(gomb);
        return new FoglalasAllapot.Szek(sorIndex, oszlopIndex);
    }

    private Button szekGombja(FoglalasAllapot.Szek szek) {
        if (szek.sor() < 0 || szek.sor() >= szekSorok.getChildren().size()) {
            return null;
        }
        List<Button> gombok = szekGombok((Pane) szekSorok.getChildren().get(szek.sor()));
        if (szek.oszlop() < 0 || szek.oszlop() >= gombok.size()) {
            return null;
        }
        return gombok.get(szek.oszlop());
    }

    private static List<Button> szekGombok(Pane sor) {
        List<Button> gombok = new ArrayList<>();
        for (Node gyerek : sor.getChildren()) {
            if (gyerek instanceof Button b) {
                gombok.add(b);
            }
        }
        return gombok;
    }

    private void hibaUzenet(String uzenet) {
        Alert alert = new Alert(Alert.AlertType.WARNING, uzenet, ButtonType.OK);
        alert.setTitle("Figyelmeztetés");
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
