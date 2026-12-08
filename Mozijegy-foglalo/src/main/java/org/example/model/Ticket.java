package org.example.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Egy jegy: egy szék (sor, székszám) egy vetítésre.
 * A screening azért van itt is, hogy egy vetítés foglalt székeit egyetlen lekérdezéssel meg lehessen kapni.
 */
@Entity
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(nullable = false)
    private Booking booking;
    @ManyToOne
    @JoinColumn(nullable = false)
    private Screening screening;
    /** a sor száma (1-től) */
    private int rowNo;
    /** a szék száma a soron belül (1-től) */
    private int seatNo;
    /** Ft */
    private int price;

    public Ticket() {
    }

    public Ticket(Screening screening, int rowNo, int seatNo, int price) {
        this.screening = screening;
        this.rowNo = rowNo;
        this.seatNo = seatNo;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public Screening getScreening() {
        return screening;
    }

    public void setScreening(Screening screening) {
        this.screening = screening;
    }

    public int getRowNo() {
        return rowNo;
    }

    public void setRowNo(int rowNo) {
        this.rowNo = rowNo;
    }

    public int getSeatNo() {
        return seatNo;
    }

    public void setSeatNo(int seatNo) {
        this.seatNo = seatNo;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return "Ticket{id=" + id + ", rowNo=" + rowNo + ", seatNo=" + seatNo + ", price=" + price + "}";
    }
}
