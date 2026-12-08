package org.example.repository;

import org.example.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * A termek elérése.
 */
public interface RoomRepository extends JpaRepository<Room, Long> {
}
