package org.example.repository;

import org.example.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * A filmek elérése.
 */
public interface MovieRepository extends JpaRepository<Movie, Long> {
}
