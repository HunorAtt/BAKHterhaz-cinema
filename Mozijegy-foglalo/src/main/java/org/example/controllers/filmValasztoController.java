package org.example.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.Pane;
import org.example.Backend;
import org.example.model.Movie;
import org.example.model.Room;
import org.example.model.Screening;
import org.example.repository.MovieRepository;
import org.example.repository.RoomRepository;
import org.example.repository.ScreeningRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

public class filmValasztoController {

    @FXML
    private DatePicker datumValaszto;

    @FXML
    public void initialize() {
        datumValaszto.setValue(LocalDate.now());
        datumValaszto.setEditable(false);
        datumValaszto.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate nap, boolean ures) {
                super.updateItem(nap, ures);
                setDisable(ures || nap.isBefore(LocalDate.now()));
            }
        });
    }

    @FXML
    void jegyfoglalas(ActionEvent event) {
        Pane kartya = (Pane) ((Button) event.getSource()).getParent();
        String cim = kartyaCime(kartya);

        Optional<ToggleButton> gomb = kivalasztottGomb(kartya);
        if (gomb.isEmpty()) {
            figyelmeztetes("Válassz időpontot ehhez a filmhez: " + cim);
            return;
        }

        LocalDate nap = datumValaszto.getValue();
        if (nap == null) {
            figyelmeztetes("Válassz dátumot!");
            return;
        }

        LocalTime ido = LocalTime.parse(gomb.get().getText().trim());
        boolean nagyTerem = nagyTeremE(gomb.get());

        MovieRepository filmek = Backend.get(MovieRepository.class);
        ScreeningRepository vetitesek = Backend.get(ScreeningRepository.class);
        RoomRepository termek = Backend.get(RoomRepository.class);

        Optional<Screening> vetites = vetitesKeresese(filmek, vetitesek, cim, nap, ido);

        if (vetites.isEmpty()) {
            vetites = vetitesLetrehozasa(filmek, vetitesek, termek, cim, nap, ido, nagyTerem);
        }

        if (vetites.isPresent()) {
            teremmegnyitasa(vetites.get());
        } else {
            figyelmeztetes("A vetítést nem sikerült létrehozni:\n"
                    + cim + ", " + nap + " " + ido);
        }
    }

    private Optional<Screening> vetitesLetrehozasa(MovieRepository filmek, ScreeningRepository vetitesek,
                                                   RoomRepository termek, String cim, LocalDate nap,
                                                   LocalTime ido, boolean nagyTerem) {
        Optional<Movie> film = filmKeresese(filmek, cim);
        Optional<Room> terem = teremKeresese(termek, nagyTerem);
        if (film.isEmpty() || terem.isEmpty()) {
            return Optional.empty();
        }
        Screening uj = new Screening(film.get(), terem.get(), LocalDateTime.of(nap, ido));
        vetitesek.save(uj);
        return Optional.of(uj);
    }

    private void teremmegnyitasa(Screening vetites) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(teremFxml(vetites)));
            Parent ujNezet = loader.load();
            Probe_controller teremController = loader.getController();
            teremController.vetitesBeallitasa(vetites);
            datumValaszto.getScene().setRoot(ujNezet);
        } catch (IOException e) {
            e.printStackTrace();
            figyelmeztetes("A terem képernyőjét nem sikerült betölteni: " + e.getMessage());
        }
    }

    static String teremFxml(Screening vetites) {
        String nev = vetites.getRoom().getName();
        boolean nagy = nev != null && nev.trim().toLowerCase().startsWith("nagy");
        return nagy
                ? "/META-INF/FXML-ek/FXMLNagyTerem.fxml"
                : "/META-INF/FXML-ek/FXMLKisTerem.fxml";
    }

    static Optional<Screening> vetitesKeresese(MovieRepository filmek, ScreeningRepository vetitesek,
                                               String cim, LocalDate nap, LocalTime ido) {
        Optional<Movie> film = filmKeresese(filmek, cim);
        if (film.isEmpty()) {
            return Optional.empty();
        }
        return vetitesek
                .findByMovieIdAndStartTimeBetweenOrderByStartTime(
                        film.get().getId(), nap.atStartOfDay(), nap.plusDays(1).atStartOfDay())
                .stream()
                .filter(v -> v.getStartTime().toLocalTime().equals(ido))
                .findFirst();
    }

    private static Optional<Movie> filmKeresese(MovieRepository filmek, String cim) {
        String keresett = cimNormalizalas(cim);
        return filmek.findAll().stream()
                .filter(f -> cimNormalizalas(f.getTitle()).equals(keresett))
                .findFirst();
    }

    private static Optional<Room> teremKeresese(RoomRepository termek, boolean nagyTerem) {
        return termek.findAll().stream()
                .filter(t -> nagyTeremNev(t.getName()) == nagyTerem)
                .findFirst();
    }

    private static boolean nagyTeremNev(String nev) {
        return nev != null && nev.trim().toLowerCase().startsWith("nagy");
    }

    private static boolean nagyTeremE(ToggleButton gomb) {
        String id = gomb.getId();
        return id != null && id.toLowerCase().contains("nagy");
    }

    static String kartyaCime(Pane kartya) {
        for (Node gyerek : kartya.getChildren()) {
            if (gyerek instanceof Label cimke) {
                return cimke.getText().trim();
            }
        }
        return "";
    }

    static Optional<ToggleButton> kivalasztottGomb(Pane kartya) {
        for (Node gomb : kartya.lookupAll(".idpont-chip")) {
            if (gomb instanceof ToggleButton t && t.isSelected()) {
                return Optional.of(t);
            }
        }
        return Optional.empty();
    }

    static Optional<LocalTime> kivalasztottIdopont(Pane kartya) {
        return kivalasztottGomb(kartya).map(t -> LocalTime.parse(t.getText().trim()));
    }

    private static String cimNormalizalas(String cim) {
        return cim == null ? "" : cim.replace('–', '-').replace('—', '-')
                .replaceAll("\\s+", " ").trim().toLowerCase();
    }

    private void figyelmeztetes(String uzenet) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, uzenet);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}