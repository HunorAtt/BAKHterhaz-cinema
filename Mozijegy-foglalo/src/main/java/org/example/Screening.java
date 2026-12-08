package org.example;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalTime;

/**
 * Egy vetítés: egy film, egy teremben, egy időpontban.
 * A felületen csak időpont van (dátum nincs), ezért startTime csak napi időpont.
 */
@Entity
public class Screening {

    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne
    @JoinColumn(nullable = false)
    private Movie movie;
    @ManyToOne
    @JoinColumn(nullable = false)
    private Room room;
    /** pl. 19:30 */
    private LocalTime startTime;

    public Screening() {
    }

    public Screening(Movie movie, Room room, LocalTime startTime) {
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

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    @Override
    public String toString() {
        return "Screening{id=" + id + ", movie=" + (movie == null ? null : movie.getTitle())
                + ", room=" + (room == null ? null : room.getName()) + ", startTime=" + startTime + "}";
    }
}
