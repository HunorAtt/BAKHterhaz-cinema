package org.example.repository;

import org.example.model.Screening;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * A vetítések elérése.
 */
public interface ScreeningRepository extends JpaRepository<Screening, Long> {

    /**
     * Egy film vetítései a megadott időszakban, kezdési idő szerint rendezve.
     * Egy napi vetítésekhez a nap kezdete és a következő nap kezdete a két határ.
     *
     * @param movieId a film azonosítója
     * @param from    az időszak kezdete
     * @param to      az időszak vége
     * @return a vetítések
     */
    List<Screening> findByMovieIdAndStartTimeBetweenOrderByStartTime(Long movieId, LocalDateTime from, LocalDateTime to);
}
