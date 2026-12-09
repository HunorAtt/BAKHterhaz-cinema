package org.example.service;

import org.example.model.Movie;
import org.example.model.Room;
import org.example.model.Screening;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ScreeningServiceTest {

    private ScreeningService screeningService;
    private Movie movie;
    private Room room;
    private LocalDateTime fixedNow;

    @BeforeEach
    void setUp() {
        screeningService = new ScreeningService();
        movie = new Movie("Bosszúállók: Doctor Doom ébredése", 151, 12, "Doom.png");
        room = new Room("Nagy terem", 7, 18);
        fixedNow = LocalDateTime.of(2026, 12, 9, 17, 15);
    }

    @Test
    @DisplayName("A 15 perces határidőn túli jövőbeli vetítés foglalható")
    void isScreeningBookable_FutureScreeningReturnsTrue() {
        // 17:31-es vetítés 17:15-kor -> 16 perccel előtte még foglalható
        Screening screening = new Screening(movie, room, LocalDateTime.of(2026, 12, 9, 17, 31));
        assertTrue(screeningService.isScreeningBookable(screening, fixedNow));
    }

    @Test
    @DisplayName("Pontosan 15 perccel kezdés előtt vagy már elkezdődött vetítés nem foglalható")
    void isScreeningBookable_AtCutoffOrPastReturnsFalse() {
        // 17:30-as vetítés 17:15-kor -> pontosan 15 perc van hátra, már zárva
        Screening atCutoff = new Screening(movie, room, LocalDateTime.of(2026, 12, 9, 17, 30));
        // 14:30-as vetítés 17:15-kor -> már elkezdődött
        Screening alreadyStarted = new Screening(movie, room, LocalDateTime.of(2026, 12, 9, 14, 30));

        assertFalse(screeningService.isScreeningBookable(atCutoff, fixedNow));
        assertFalse(screeningService.isScreeningBookable(alreadyStarted, fixedNow));
    }

    @Test
    @DisplayName("Idősáv (LocalDate + LocalTime) foglalhatóságának ellenőrzése mai és holnapi napra")
    void isSlotBookable_ChecksDateAndTimeCorrectly() {
        LocalDate today = LocalDate.of(2026, 12, 9);
        LocalDate tomorrow = LocalDate.of(2026, 12, 10);

        assertFalse(screeningService.isSlotBookable(today, LocalTime.of(14, 30), fixedNow));
        assertFalse(screeningService.isSlotBookable(today, LocalTime.of(17, 30), fixedNow));
        assertTrue(screeningService.isSlotBookable(today, LocalTime.of(19, 30), fixedNow));
        assertTrue(screeningService.isSlotBookable(tomorrow, LocalTime.of(14, 30), fixedNow));
    }

    @Test
    @DisplayName("A szűrő eltávolítja a lejárt vetítéseket és időrendbe rendezi az elérhetőket")
    void filterBookableScreenings_FiltersAndSortsChronologically() {
        Screening past = new Screening(movie, room, LocalDateTime.of(2026, 12, 9, 14, 30));
        Screening lateEvening = new Screening(movie, room, LocalDateTime.of(2026, 12, 9, 21, 0));
        Screening primeEvening = new Screening(movie, room, LocalDateTime.of(2026, 12, 9, 19, 30));

        List<Screening> result = screeningService.filterBookableScreenings(
                List.of(lateEvening, past, primeEvening), fixedNow
        );

        assertEquals(2, result.size());
        assertEquals(LocalTime.of(19, 30), result.get(0).getStartTime().toLocalTime());
        assertEquals(LocalTime.of(21, 0), result.get(1).getStartTime().toLocalTime());
    }

    @Test
    @DisplayName("Null bemenetek esetén IllegalArgumentException-t dob")
    void nullInputs_ThrowException() {
        Screening valid = new Screening(movie, room, LocalDateTime.of(2026, 12, 9, 19, 30));

        assertThrows(IllegalArgumentException.class, () -> screeningService.isScreeningBookable(null, fixedNow));
        assertThrows(IllegalArgumentException.class, () -> screeningService.isScreeningBookable(valid, null));
        assertThrows(IllegalArgumentException.class, () -> screeningService.isSlotBookable(null, LocalTime.NOON, fixedNow));
        assertThrows(IllegalArgumentException.class, () -> screeningService.filterBookableScreenings(null, fixedNow));
    }
}