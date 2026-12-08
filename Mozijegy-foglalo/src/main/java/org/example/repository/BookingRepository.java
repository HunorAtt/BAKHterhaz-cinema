package org.example.repository;

import org.example.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * A foglalások elérése. A mentés és a törlés a jegyekkel együtt történik.
 */
public interface BookingRepository extends JpaRepository<Booking, Long> {

    /**
     * Foglalás keresése a foglalási kódja alapján.
     *
     * @param code a foglalási kód
     * @return a foglalás, ha létezik
     */
    Optional<Booking> findByCode(String code);
}
