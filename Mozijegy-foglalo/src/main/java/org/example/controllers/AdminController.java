package org.example.controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.stage.Window;
import org.example.Backend;
import org.example.model.Booking;
import org.example.model.Ticket;
import org.example.repository.BookingRepository;
import org.example.repository.TicketRepository;
import org.example.service.BookingCodeGenerator;
import org.example.service.RoomOccupancyService;

import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Az admin felület kontrollere: a leadott foglalások listája, keresés és törlés.
 */
public class AdminController {

    private static final DateTimeFormatter IDOPONT = DateTimeFormatter.ofPattern("yyyy.MM.dd. HH:mm");

    @FXML
    private TextField foglalasKeresoField;
    @FXML
    private TableView<Booking> foglalasokTabla;
    @FXML
    private TableColumn<Booking, String> colKod;
    @FXML
    private TableColumn<Booking, String> colNev;
    @FXML
    private TableColumn<Booking, String> colEmail;
    @FXML
    private TableColumn<Booking, String> colFilm;
    @FXML
    private TableColumn<Booking, String> colIdopont;
    @FXML
    private TableColumn<Booking, String> colTerem;
    @FXML
    private TableColumn<Booking, String> colSzekek;
    @FXML
    private TableColumn<Booking, String> colOsszeg;
    @FXML
    private Label foglalasDarabLabel;

    private final RoomOccupancyService occupancyService = new RoomOccupancyService();
    private final BookingCodeGenerator codeGenerator = new BookingCodeGenerator();

    /** A foglalások tárolója, első használatkor a backendtől kérjük el. */
    BookingRepository tarolo;

    /**
     * Beállítja az oszlopokat, a keresést és az automatikus frissítést, majd betölti a foglalásokat.
     */
    @FXML
    public void initialize() {
        colKod.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCode()));
        colNev.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colFilm.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getScreening().getMovie().getTitle()));
        colIdopont.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getScreening().getStartTime().format(IDOPONT)));
        colTerem.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getScreening().getRoom().getName()));
        colSzekek.setCellValueFactory(c -> new SimpleStringProperty(szekekSzovege(c.getValue().getTickets())));
        colOsszeg.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTotalPrice() + " Ft"));

        tooltippel(colEmail);
        tooltippel(colFilm);
        tooltippel(colSzekek);

        foglalasokTabla.setPlaceholder(new Label("Nincs megjeleníthető foglalás."));
        foglalasKeresoField.textProperty().addListener((figyelt, regi, uj) -> frissites());

        foglalasokTabla.getSelectionModel().selectedItemProperty().addListener((obs, regi, kijelolt) -> {
            if (kijelolt != null && kijelolt.getScreening() != null) {
                try {
                    List<Ticket> vetitesJegyei = Backend.get(TicketRepository.class)
                            .findByScreeningId(kijelolt.getScreening().getId());
                    int szabad = occupancyService.calculateAvailableSeats(kijelolt.getScreening(), vetitesJegyei);
                    int osszes = occupancyService.calculateTotalCapacity(kijelolt.getScreening().getRoom());
                    double szazalek = occupancyService.calculateOccupancyPercentage(kijelolt.getScreening(), vetitesJegyei);
                    String statusz = occupancyService.isSoldOut(kijelolt.getScreening(), vetitesJegyei) ? " [TELT HÁZ]" : "";

                    foglalasDarabLabel.setText(foglalasokTabla.getItems().size() + " foglalás  |  Kijelölt vetítés ("
                            + kijelolt.getScreening().getRoom().getName() + "): "
                            + szabad + "/" + osszes + " szabad hely (" + szazalek + "% telítettség)" + statusz);
                } catch (IllegalArgumentException | IllegalStateException e) {
                    foglalasDarabLabel.setText(foglalasokTabla.getItems().size() + " foglalás");
                }
            } else {
                foglalasDarabLabel.setText(foglalasokTabla.getItems().size() + " foglalás");
            }
        });

        foglalasokTabla.sceneProperty().addListener((figyelt, regi, scene) -> {
            if (scene != null) {
                ablakFigyelese(scene.getWindow());
                scene.windowProperty().addListener((f, r, ablak) -> ablakFigyelese(ablak));
            }
        });

        frissites();
    }

    /**
     * Az admin ablak minden visszakapott fókuszánál újratölti a listát, így a másik ablakban
     * leadott foglalások is megjelennek.
     *
     * @param ablak az admin ablak
     */
    private void ablakFigyelese(Window ablak) {
        if (ablak != null) {
            ablak.focusedProperty().addListener((figyelt, regi, fokuszban) -> {
                if (fokuszban) {
                    frissites();
                }
            });
        }
    }

    /**
     * A "Frissítés" gomb.
     *
     * @param event a gomb eseménye
     */
    @FXML
    void frissitesGomb(ActionEvent event) {
        frissites();
    }

    /**
     * Újratölti a táblázatot az adatbázisból a keresőmező szövege szerint, és megtartja a kijelölést.
     */
    void frissites() {
        Booking kijelolt = foglalasokTabla.getSelectionModel().getSelectedItem();
        Long kijeloltId = kijelolt == null ? null : kijelolt.getId();

        List<Booking> talalatok = foglalasok(foglalasKeresoField.getText());
        foglalasokTabla.setItems(FXCollections.observableArrayList(talalatok));
        foglalasDarabLabel.setText(talalatok.size() + " foglalás");

        if (kijeloltId != null) {
            talalatok.stream()
                    .filter(f -> Objects.equals(f.getId(), kijeloltId))
                    .findFirst()
                    .ifPresent(f -> foglalasokTabla.getSelectionModel().select(f));
        }
    }

    /**
     * A foglalások a keresőszöveg szerint: üres szövegnél mind, egyébként a név vagy a film címe alapján.
     *
     * @param keresoszoveg a keresőmező szövege
     * @return a foglalások, a legutóbbi elöl
     */
    List<Booking> foglalasok(String keresoszoveg) {
        String szoveg = keresoszoveg == null ? "" : keresoszoveg.trim();
        if (szoveg.isEmpty()) {
            return tarolo().findAllByOrderByIdDesc();
        }
        if (codeGenerator.isValidFormat(szoveg.toUpperCase())) {
            return tarolo().findByCode(szoveg.toUpperCase())
                    .map(List::of)
                    .orElseGet(List::of);
        }
        return tarolo().findByNameContainingIgnoreCaseOrScreeningMovieTitleContainingIgnoreCaseOrderByIdDesc(
                szoveg, szoveg);
    }

    /**
     * A "Kijelölt foglalás törlése" gomb: megerősítés után törli a kijelölt foglalást a jegyeivel együtt.
     *
     * @param event a gomb eseménye
     */
    @FXML
    void foglalasTorlese(ActionEvent event) {
        Booking kijelolt = foglalasokTabla.getSelectionModel().getSelectedItem();
        if (kijelolt == null) {
            Alert figyelmeztetes = new Alert(Alert.AlertType.INFORMATION, "Előbb jelölj ki egy foglalást a listában.",
                    ButtonType.OK);
            figyelmeztetes.setHeaderText(null);
            figyelmeztetes.showAndWait();
            return;
        }

        ButtonType torles = new ButtonType("Törlés", ButtonBar.ButtonData.OK_DONE);
        ButtonType megse = new ButtonType("Mégse", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert megerosites = new Alert(Alert.AlertType.CONFIRMATION,
                "Biztosan törlöd a(z) " + kijelolt.getCode() + " kódú foglalást (" + kijelolt.getName() + ")?",
                torles, megse);
        megerosites.setHeaderText(null);
        Optional<ButtonType> valasz = megerosites.showAndWait();
        if (valasz.isPresent() && valasz.get() == torles) {
            foglalasTorlese(kijelolt);
            frissites();
        }
    }

    private void hibaUzenet(String uzenet) {
        Alert alert = new Alert(Alert.AlertType.WARNING, uzenet, ButtonType.OK);
        alert.setTitle("Figyelmeztetés");
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    /**
     * Törli a foglalást az adatbázisból (a jegyei vele együtt törlődnek).
     *
     * @param foglalas a törlendő foglalás
     */
    void foglalasTorlese(Booking foglalas) {
        tarolo().deleteById(foglalas.getId());
    }

    /**
     * A foglalt székek olvasható szövege soronként csoportosítva, például "2. sor: 5, 6; 3. sor: 1".
     *
     * @param jegyek a foglalás jegyei
     * @return a székek szövege
     */
    static String szekekSzovege(List<Ticket> jegyek) {
        return jegyek.stream()
                .collect(Collectors.groupingBy(Ticket::getRowNo, TreeMap::new,
                        Collectors.mapping(Ticket::getSeatNo, Collectors.toList())))
                .entrySet().stream()
                .map(sor -> sor.getKey() + ". sor: " + sor.getValue().stream()
                        .sorted(Comparator.naturalOrder())
                        .map(String::valueOf)
                        .collect(Collectors.joining(", ")))
                .collect(Collectors.joining("; "));
    }

    /**
     * A hosszú szövegű oszlop celláiban egérrel fölé víve a teljes szöveg megjelenik.
     *
     * @param oszlop az oszlop
     */
    private static void tooltippel(TableColumn<Booking, String> oszlop) {
        oszlop.setCellFactory(o -> new TableCell<>() {
            @Override
            protected void updateItem(String szoveg, boolean ures) {
                super.updateItem(szoveg, ures);
                setText(ures ? null : szoveg);
                setTooltip(ures || szoveg == null ? null : new Tooltip(szoveg));
            }
        });
    }

    private BookingRepository tarolo() {
        if (tarolo == null) {
            tarolo = Backend.get(BookingRepository.class);
        }
        return tarolo;
    }
}
