package org.example.repository;

import org.example.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * A jegyek elérése.
 */
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    /**
     * Egy vetítés már eladott jegyei (sor és székszám), ezekből látszik, mely székek foglaltak.
     *
     * @param screeningId a vetítés azonosítója
     * @return a vetítés jegyei
     */
    List<Ticket> findByScreeningId(Long screeningId);
}
