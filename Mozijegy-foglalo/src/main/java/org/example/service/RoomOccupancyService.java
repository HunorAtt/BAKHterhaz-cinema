package org.example.service;

import org.example.model.Room;
import org.example.model.Screening;
import org.example.model.Ticket;

import java.util.Collection;

public class RoomOccupancyService {

    /**
     * Kiszámítja a terem teljes befogadóképességét (sorok száma × székek száma soronként).
     */
    public int calculateTotalCapacity(Room room) {
        if (room == null) {
            throw new IllegalArgumentException("A terem nem lehet null.");
        }
        if (room.getRowCount() <= 0 || room.getSeatsPerRow() <= 0) {
            throw new IllegalArgumentException("A terem sorainak es szekeinek szama pozitiv kell legyen.");
        }
        return room.getRowCount() * room.getSeatsPerRow();
    }

    /**
     * Kiszámítja a szabad helyek számát egy adott vetítésen a már eladott jegyek alapján.
     */
    public int calculateAvailableSeats(Screening screening, Collection<Ticket> soldTickets) {
        if (screening == null || screening.getRoom() == null) {
            throw new IllegalArgumentException("A vetites es a hozza tartozo terem nem lehet null.");
        }
        int capacity = calculateTotalCapacity(screening.getRoom());
        int bookedCount = (soldTickets == null) ? 0 : soldTickets.size();

        if (bookedCount > capacity) {
            throw new IllegalStateException("Az eladott jegyek szama (" + bookedCount
                    + ") meghaladja a terem kapacitasat (" + capacity + ").");
        }
        return capacity - bookedCount;
    }

    /**
     * Kiszámítja a vetítés telítettségét százalékban (0.0 és 100.0 között, egy tizedesjegyre kerekítve).
     */
    public double calculateOccupancyPercentage(Screening screening, Collection<Ticket> soldTickets) {
        int capacity = calculateTotalCapacity(screening == null ? null : screening.getRoom());
        int available = calculateAvailableSeats(screening, soldTickets);
        int booked = capacity - available;

        double rawPercentage = ((double) booked / capacity) * 100.0;
        return Math.round(rawPercentage * 10.0) / 10.0;
    }

    /**
     * Igazat ad vissza, ha a vetítésen elfogyott az összes szabad hely (telt ház).
     */
    public boolean isSoldOut(Screening screening, Collection<Ticket> soldTickets) {
        return calculateAvailableSeats(screening, soldTickets) == 0;
    }
}