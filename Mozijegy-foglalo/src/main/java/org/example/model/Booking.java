package org.example.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import org.example.Discount;

import java.util.ArrayList;
import java.util.List;

/**
 * Egy foglalás: a Lefoglalas.fxml űrlap adatai (név, e-mail, telefon, fizetési mód),
 * a kiválasztott vetítés és a jegyek. A végösszeget úgy mentjük, ahogy a kliens küldi.
 */
@Entity
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** rövid foglalási kód, amivel a foglalás visszakereshető */
    @Column(nullable = false, unique = true)
    private String code;
    @ManyToOne
    @JoinColumn(nullable = false)
    private Screening screening;
    private String name;
    private String email;
    private String phone;
    private String paymentMethod;
    @Enumerated(EnumType.STRING)
    private Discount discount = Discount.none;
    /** Ft */
    private int totalPrice;

    /** a foglalás jegyei, a foglalással együtt töltődnek be, hogy a frontend a kapcsolat lezárása után is elérje őket */
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Ticket> tickets = new ArrayList<>();

    public Booking() {
    }

    public Booking(String code, Screening screening, String name, String email, String phone,
                   String paymentMethod, Discount discount, int totalPrice) {
        this.code = code;
        this.screening = screening;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.paymentMethod = paymentMethod;
        this.discount = discount;
        this.totalPrice = totalPrice;
    }

    /** Jegy hozzáadása a foglaláshoz (mindkét irányban beállítja a kapcsolatot). */
    public void addTicket(Ticket ticket) {
        ticket.setBooking(this);
        tickets.add(ticket);
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Screening getScreening() {
        return screening;
    }

    public void setScreening(Screening screening) {
        this.screening = screening;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public Discount getDiscount() {
        return discount;
    }

    public void setDiscount(Discount discount) {
        this.discount = discount;
    }

    public int getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(int totalPrice) {
        this.totalPrice = totalPrice;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }

    @Override
    public String toString() {
        return "Booking{id=" + id + ", code='" + code + "', name='" + name + "', email='" + email
                + "', paymentMethod='" + paymentMethod + "', discount=" + discount
                + ", totalPrice=" + totalPrice + ", tickets=" + tickets.size() + "}";
    }
}
