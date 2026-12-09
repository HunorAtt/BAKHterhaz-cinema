package org.example.service;

import org.example.controllers.FoglalasAllapot;
import org.example.model.Screening;
import org.example.model.Ticket;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class BookingValidator {

    public static final int MIN_SEATS_PER_BOOKING = 1;
    public static final int MAX_SEATS_PER_BOOKING = 10;
    public static final int BOOKING_CUTOFF_MINUTES = 15;

    /**
     * Teljes foglalási validáció (székszám, vetítési időpont, dupla foglalás ellenőrzése).
     */
    public void validateBooking(Screening screening,
                                Collection<FoglalasAllapot.Szek> selectedSeats,
                                Collection<Ticket> existingTickets) {
        validateBooking(screening, selectedSeats, existingTickets, LocalDateTime.now());
    }

    /**
     * Determinisztikus időponttal hívható validáció (unit tesztekhez és üzleti logikához).
     */
    public void validateBooking(Screening screening,
                                Collection<FoglalasAllapot.Szek> selectedSeats,
                                Collection<Ticket> existingTickets,
                                LocalDateTime now) {
        validateScreeningTime(screening, now);
        validateSeatSelection(selectedSeats);
        validateSeatsAvailable(selectedSeats, existingTickets);
    }

    /**
     * Ellenőrzi, hogy legalább 1 és legfeljebb 10 szék van-e kiválasztva.
     */
    public void validateSeatSelection(Collection<FoglalasAllapot.Szek> selectedSeats) {
        if (selectedSeats == null || selectedSeats.size() < MIN_SEATS_PER_BOOKING) {
            throw new IllegalArgumentException("Legalabb egy szeket ki kell valasztani a foglalashoz.");
        }
        if (selectedSeats.size() > MAX_SEATS_PER_BOOKING) {
            throw new IllegalArgumentException(
                    "Egyszerre legfeljebb " + MAX_SEATS_PER_BOOKING + " jegy foglalhato."
            );
        }
    }

    /**
     * Ellenőrzi, hogy a vetítés még nem kezdődött-e el, és nem léptük-e túl
     * a kezdés előtti 15 perces foglalási határidőt.
     */
    public void validateScreeningTime(Screening screening, LocalDateTime now) {
        if (screening == null || screening.getStartTime() == null) {
            throw new IllegalArgumentException("A vetites es annak idopontja nem lehet null.");
        }
        if (now == null) {
            throw new IllegalArgumentException("Az aktualis idopont nem lehet null.");
        }

        LocalDateTime latestBookingTime = screening.getStartTime().minusMinutes(BOOKING_CUTOFF_MINUTES);
        if (!now.isBefore(latestBookingTime)) {
            throw new IllegalArgumentException(
                    "Erre a vetitesre mar nem lehet online jegyet foglalni (a kezdes elott "
                            + BOOKING_CUTOFF_MINUTES + " perccel zarul a foglalas)."
            );
        }
    }

    /**
     * Ellenőrzi, hogy a kiválasztott (0-indexelt) székek közül egyik sem szerepel-e
     * az adott vetítéshez már eladott (1-indexelt) jegyek között.
     */
    public void validateSeatsAvailable(Collection<FoglalasAllapot.Szek> selectedSeats,
                                       Collection<Ticket> existingTickets) {
        if (existingTickets == null || existingTickets.isEmpty() || selectedSeats == null) {
            return;
        }

        Set<FoglalasAllapot.Szek> alreadyBooked = new HashSet<>();
        for (Ticket ticket : existingTickets) {
            alreadyBooked.add(new FoglalasAllapot.Szek(ticket.getRowNo() - 1, ticket.getSeatNo() - 1));
        }

        for (FoglalasAllapot.Szek seat : selectedSeats) {
            if (alreadyBooked.contains(seat)) {
                throw new IllegalArgumentException(
                        "A kivalasztott szek (" + (seat.sor() + 1) + ". sor, "
                                + (seat.oszlop() + 1) + ". szek) idokozben mar foglalt lett!"
                );
            }
        }
    }
}