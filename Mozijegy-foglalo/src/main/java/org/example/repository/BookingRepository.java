package org.example.repository;

import org.example.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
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

    /**
     * Az összes foglalás, a legutóbbi elöl (az admin felület foglaláslistájához).
     *
     * @return a foglalások
     */
    List<Booking> findAllByOrderByIdDesc();

    /**
     * Foglalások keresése a foglaló neve vagy a film címe alapján (a szövegrészletre, kis- és nagybetűk
     * megkülönböztetése nélkül), a legutóbbi elöl.
     *
     * @param name       a név egy része
     * @param movieTitle a film címének egy része
     * @return a találatok
     */
    List<Booking> findByNameContainingIgnoreCaseOrScreeningMovieTitleContainingIgnoreCaseOrderByIdDesc(
            String name, String movieTitle);
}
