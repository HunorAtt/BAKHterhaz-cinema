package org.example.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.Pane;
import org.example.Backend;
import org.example.model.Movie;
import org.example.model.Screening;
import org.example.repository.MovieRepository;
import org.example.repository.ScreeningRepository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

/**
 * A filmválasztó képernyő kontrollere.
 */
public class filmValasztoController {

    @FXML
    private DatePicker datumValaszto;

    /**
     * A "Jegyfoglalás" gomb: a kártya filmjéből, a kiválasztott napból és időpontból megkeresi
     * az adatbázisban a vetítést. Egyelőre a konzolra írja a találatot.
     *
     * @param event a gomb eseménye
     */
    @FXML
    void jegyfoglalas(ActionEvent event) {
        Pane kartya = (Pane) ((Button) event.getSource()).getParent();
        String cim = kartyaCime(kartya);
        Optional<LocalTime> ido = kivalasztottIdopont(kartya);
        if (ido.isEmpty()) {
            System.out.println("Válassz időpontot ehhez a filmhez: " + cim);
            return;
        }
        LocalDate nap = datumValaszto.getValue() != null ? datumValaszto.getValue() : LocalDate.now();

        Optional<Screening> vetites = vetitesKeresese(
                Backend.get(MovieRepository.class), Backend.get(ScreeningRepository.class), cim, nap, ido.get());

        if (vetites.isPresent()) {
            teremmegnyitasa(vetites.get());
        } else {
            System.out.println("Nincs ilyen vetítés: " + cim + ", " + nap + " " + ido.get());
        }
    }

    /**
     * Megnyitja a vetítés termének képernyőjét, és átadja neki a vetítést.
     *
     * @param vetites a kiválasztott vetítés
     */
    private void teremmegnyitasa(Screening vetites) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(teremFxml(vetites)));
            Parent ujNezet = loader.load();
            Probe_controller teremController = loader.getController();
            teremController.vetitesBeallitasa(vetites);
            datumValaszto.getScene().setRoot(ujNezet);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * A vetítés termének FXML fájlja: a "Nagy terem" a nagy terem képernyőjét kapja,
     * minden más terem a kis terem képernyőjét.
     *
     * @param vetites a vetítés
     * @return az FXML elérési útja
     */
    static String teremFxml(Screening vetites) {
        return "Nagy terem".equals(vetites.getRoom().getName())
                ? "/META-INF/FXML-ek/FXMLNagyTerem.fxml"
                : "/META-INF/FXML-ek/FXMLKisTerem.fxml";
    }

    /**
     * Megkeresi a vetítést az adatbázisban.
     *
     * @param filmek    a filmek repository-ja
     * @param vetitesek a vetítések repository-ja
     * @param cim       a film címe
     * @param nap       a nap
     * @param ido       a kezdési időpont
     * @return a vetítés, ha létezik
     */
    static Optional<Screening> vetitesKeresese(MovieRepository filmek, ScreeningRepository vetitesek,
                                               String cim, LocalDate nap, LocalTime ido) {
        Optional<Movie> film = filmek.findAll().stream()
                .filter(f -> f.getTitle().equals(cim))
                .findFirst();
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

    /**
     * A film kártyájának címe: a kártya első közvetlen címkéje, szóközök nélkül.
     *
     * @param kartya a film kártyája
     * @return a film címe
     */
    static String kartyaCime(Pane kartya) {
        for (Node gyerek : kartya.getChildren()) {
            if (gyerek instanceof Label cimke) {
                return cimke.getText().trim();
            }
        }
        return "";
    }

    /**
     * A kártyán kiválasztott időpont-gomb ideje.
     *
     * @param kartya a film kártyája
     * @return az időpont, ha van kiválasztva
     */
    static Optional<LocalTime> kivalasztottIdopont(Pane kartya) {
        for (Node gomb : kartya.lookupAll(".idpont-chip")) {
            if (gomb instanceof ToggleButton t && t.isSelected()) {
                return Optional.of(LocalTime.parse(t.getText().trim()));
            }
        }
        return Optional.empty();
    }
}
