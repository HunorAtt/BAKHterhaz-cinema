package org.example.service;

import org.example.controllers.FoglalasAllapot;
import org.example.model.Movie;
import org.example.model.Room;
import org.example.model.Screening;
import org.example.model.Ticket;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookingValidatorTest {

    private BookingValidator validator;
    private Screening futureScreening;
    private LocalDateTime fixedNow;

    @BeforeEach
    void setUp() {
        validator = new BookingValidator();
        fixedNow = LocalDateTime.of(2026, 12, 10, 18, 0);

        Movie movie = new Movie("Dűne", 155, 16, "dune.png");
        Room room = new Room("Nagy terem", 7, 18);
        // Vetítés 19:30-kor (1,5 órával fixedNow után)
        futureScreening = new Screening(movie, room, LocalDateTime.of(2026, 12, 10, 19, 30));
    }

    @Test
    @DisplayName("Érvényes foglalás szabad székekkel és megfelelő időpontban hiba nélkül lefut")
    void validateBooking_ValidRequestPasses() {
        List<FoglalasAllapot.Szek> selectedSeats = List.of(
                new FoglalasAllapot.Szek(2, 5),
                new FoglalasAllapot.Szek(2, 6)
        );
        List<Ticket> existingTickets = List.of(
                new Ticket(futureScreening, 3, 5, 2500) // 2. sor (0-index: 2), 4. szék (0-index: 4)
        );

        assertDoesNotThrow(() ->
                validator.validateBooking(futureScreening, selectedSeats, existingTickets, fixedNow));
    }

    @Test
    @DisplayName("Szék nélküli vagy üres listás foglalás kivételt dob")
    void validateSeatSelection_EmptyOrNullThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                validator.validateSeatSelection(null));
        assertThrows(IllegalArgumentException.class, () ->
                validator.validateSeatSelection(Collections.emptyList()));
    }

    @Test
    @DisplayName("Pontosan 10 szék még engedélyezett, 11 szék már kivételt dob")
    void validateSeatSelection_MaxLimitEnforced() {
        List<FoglalasAllapot.Szek> tenSeats = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            tenSeats.add(new FoglalasAllapot.Szek(0, i));
        }
        assertDoesNotThrow(() -> validator.validateSeatSelection(tenSeats));

        List<FoglalasAllapot.Szek> elevenSeats = new ArrayList<>(tenSeats);
        elevenSeats.add(new FoglalasAllapot.Szek(0, 10));
        assertThrows(IllegalArgumentException.class, () ->
                validator.validateSeatSelection(elevenSeats));
    }

    @Test
    @DisplayName("Múltbeli vagy a 15 perces zárási határidőn belüli vetítésre nem lehet foglalni")
    void validateScreeningTime_PastOrWithinCutoffThrowsException() {
        // Pontosan 15 perccel előtte (19:15) már nem foglalható
        LocalDateTime atCutoff = LocalDateTime.of(2026, 12, 10, 19, 15);
        assertThrows(IllegalArgumentException.class, () ->
                validator.validateScreeningTime(futureScreening, atCutoff));

        // 16 perccel előtte (19:14) még foglalható
        LocalDateTime beforeCutoff = LocalDateTime.of(2026, 12, 10, 19, 14);
        assertDoesNotThrow(() ->
                validator.validateScreeningTime(futureScreening, beforeCutoff));

        // Már elkezdődött vetítés (20:00)
        LocalDateTime afterStart = LocalDateTime.of(2026, 12, 10, 20, 0);
        assertThrows(IllegalArgumentException.class, () ->
                validator.validateScreeningTime(futureScreening, afterStart));
    }

    @Test
    @DisplayName("Időközben más által lefoglalt szék esetén (1-indexelt Ticket vs 0-indexelt Szek) kivételt dob")
    void validateSeatsAvailable_OverlappingSeatThrowsException() {
        // A felhasználó a 0-indexelt (1, 4) széket választotta -> ez a 2. sor 5. széke
        List<FoglalasAllapot.Szek> selectedSeats = List.of(new FoglalasAllapot.Szek(1, 4));
        // Az adatbázisban már van jegy a 2. sor 5. székére (rowNo=2, seatNo=5)
        List<Ticket> existingTickets = List.of(new Ticket(futureScreening, 2, 5, 2500));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                validator.validateSeatsAvailable(selectedSeats, existingTickets));
        assertTrue(ex.getMessage().contains("2. sor, 5. szek"));
    }
}