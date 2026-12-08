package org.example.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

/**
 * Egy vetítés: egy film, egy teremben, egy konkrét napon és időpontban.
 */
@Entity
public class Screening {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(nullable = false)
    private Movie movie;
    @ManyToOne
    @JoinColumn(nullable = false)
    private Room room;
    /** a vetítés kezdete (nap és időpont), pl. 2026-12-10 19:30 */
    private LocalDateTime startTime;

    public Screening() {
    }

    public Screening(Movie movie, Room room, LocalDateTime startTime) {
        this.movie = movie;
        this.room = room;
        this.startTime = startTime;
    }

    public Long getId() {
        return id;
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    @Override
    public String toString() {
        return "Screening{id=" + id + ", movie=" + (movie == null ? null : movie.getTitle())
                + ", room=" + (room == null ? null : room.getName()) + ", startTime=" + startTime + "}";
    }
}
