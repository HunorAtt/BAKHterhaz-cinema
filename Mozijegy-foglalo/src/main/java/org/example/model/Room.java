package org.example.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Egy terem. A székeket nem tároljuk külön: a terem mérete (sorok x székek soronként) elég. */
@Entity
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /** pl. "Nagy terem" */
    @Column(nullable = false)
    private String name;
    /** sorok száma */
    private int rowCount;
    /** székek száma soronként */
    private int seatsPerRow;

    public Room() {
    }

    public Room(String name, int rowCount, int seatsPerRow) {
        this.name = name;
        this.rowCount = rowCount;
        this.seatsPerRow = seatsPerRow;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getRowCount() {
        return rowCount;
    }

    public void setRowCount(int rowCount) {
        this.rowCount = rowCount;
    }

    public int getSeatsPerRow() {
        return seatsPerRow;
    }

    public void setSeatsPerRow(int seatsPerRow) {
        this.seatsPerRow = seatsPerRow;
    }

    @Override
    public String toString() {
        return "Room{id=" + id + ", name='" + name + "', rowCount=" + rowCount
                + ", seatsPerRow=" + seatsPerRow + "}";
    }
}
