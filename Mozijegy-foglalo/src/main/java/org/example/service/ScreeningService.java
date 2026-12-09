package org.example.service;

import org.example.model.Screening;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

public class ScreeningService {

    public static final int BOOKING_CUTOFF_MINUTES = 15;

    /**
     * Eldönti, hogy egy konkrét vetítésre lehet-e még jegyet foglalni a megadott időpontban.
     * A foglalás a vetítés kezdete előtt 15 perccel zárul.
     */
    public boolean isScreeningBookable(Screening screening, LocalDateTime now) {
        if (screening == null || screening.getStartTime() == null) {
            throw new IllegalArgumentException("A vetites es annak kezdesi idopontja nem lehet null.");
        }
        if (now == null) {
            throw new IllegalArgumentException("Az aktualis idopont nem lehet null.");
        }

        LocalDateTime cutoffTime = screening.getStartTime().minusMinutes(BOOKING_CUTOFF_MINUTES);
        return now.isBefore(cutoffTime);
    }

    /**
     * A filmválasztó képernyő (DatePicker + idősáv gomb) számára ellenőrzi,
     * hogy az adott dátum és óra:perc kombináció még foglalható-e.
     */
    public boolean isSlotBookable(LocalDate date, LocalTime time, LocalDateTime now) {
        if (date == null || time == null || now == null) {
            throw new IllegalArgumentException("A datum, az idopont es az aktualis ido nem lehet null.");
        }

        LocalDateTime screeningStart = LocalDateTime.of(date, time);
        LocalDateTime cutoffTime = screeningStart.minusMinutes(BOOKING_CUTOFF_MINUTES);
        return now.isBefore(cutoffTime);
    }

    /**
     * Kiszűri a már nem foglalható vetítéseket, és a maradékot kezdési időpont szerint növekvő sorrendbe rendezi.
     */
    public List<Screening> filterBookableScreenings(Collection<Screening> screenings, LocalDateTime now) {
        if (screenings == null) {
            throw new IllegalArgumentException("A vetitesek listaja nem lehet null.");
        }
        if (now == null) {
            throw new IllegalArgumentException("Az aktualis idopont nem lehet null.");
        }

        return screenings.stream()
                .filter(s -> s != null && s.getStartTime() != null)
                .filter(s -> isScreeningBookable(s, now))
                .sorted(Comparator.comparing(Screening::getStartTime))
                .toList();
    }
}