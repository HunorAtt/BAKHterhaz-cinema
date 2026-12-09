package org.example.service;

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

class RoomOccupancyServiceTest {

    private RoomOccupancyService occupancyService;
    private Room smallRoom;
    private Room largeRoom;
    private Screening smallRoomScreening;

    @BeforeEach
    void setUp() {
        occupancyService = new RoomOccupancyService();
        Movie movie = new Movie("Az elrabolt lány", 151, 12, "elrabolt.png");
        smallRoom = new Room("Kis terem", 4, 15);   // 60 hely
        largeRoom = new Room("Nagy terem", 7, 18);  // 126 hely
        smallRoomScreening = new Screening(movie, smallRoom, LocalDateTime.of(2026, 12, 10, 17, 30));
    }

    @Test
    @DisplayName("A Kis terem (60) és a Nagy terem (126) teljes kapacitását helyesen számolja")
    void calculateTotalCapacity_ReturnsExpectedSeatCount() {
        assertEquals(60, occupancyService.calculateTotalCapacity(smallRoom));
        assertEquals(126, occupancyService.calculateTotalCapacity(largeRoom));
    }

    @Test
    @DisplayName("Üres terem esetén minden hely szabad és a telítettség 0.0%")
    void emptyScreening_HasFullAvailabilityAndZeroOccupancy() {
        assertEquals(60, occupancyService.calculateAvailableSeats(smallRoomScreening, Collections.emptyList()));
        assertEquals(0.0, occupancyService.calculateOccupancyPercentage(smallRoomScreening, null));
        assertFalse(occupancyService.isSoldOut(smallRoomScreening, Collections.emptyList()));
    }

    @Test
    @DisplayName("15 eladott jegynél a 60 fős Kis teremben 45 hely szabad és 25.0% a telítettség")
    void partialOccupancy_CalculatesRemainingSeatsAndPercentage() {
        List<Ticket> tickets = createTickets(smallRoomScreening, 15);

        assertEquals(45, occupancyService.calculateAvailableSeats(smallRoomScreening, tickets));
        assertEquals(25.0, occupancyService.calculateOccupancyPercentage(smallRoomScreening, tickets));
        assertFalse(occupancyService.isSoldOut(smallRoomScreening, tickets));
    }

    @Test
    @DisplayName("60 eladott jegynél a Kis terem telt házas (0 szabad hely, 100.0%)")
    void fullOccupancy_MarksScreeningAsSoldOut() {
        List<Ticket> tickets = createTickets(smallRoomScreening, 60);

        assertEquals(0, occupancyService.calculateAvailableSeats(smallRoomScreening, tickets));
        assertEquals(100.0, occupancyService.calculateOccupancyPercentage(smallRoomScreening, tickets));
        assertTrue(occupancyService.isSoldOut(smallRoomScreening, tickets));
    }

    @Test
    @DisplayName("Kapacitást meghaladó jegyszám vagy érvénytelen terem esetén kivételt dob")
    void invalidInputs_ThrowExceptions() {
        List<Ticket> overbooked = createTickets(smallRoomScreening, 61);
        assertThrows(IllegalStateException.class, () ->
                occupancyService.calculateAvailableSeats(smallRoomScreening, overbooked));

        Room invalidRoom = new Room("Hibás terem", 0, 10);
        assertThrows(IllegalArgumentException.class, () ->
                occupancyService.calculateTotalCapacity(invalidRoom));
        assertThrows(IllegalArgumentException.class, () ->
                occupancyService.calculateTotalCapacity(null));
    }

    private List<Ticket> createTickets(Screening screening, int count) {
        List<Ticket> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(new Ticket(screening, (i / 15) + 1, (i % 15) + 1, 2500));
        }
        return list;
    }
}