package org.example.service;

import org.example.Customer;

public class CustomerValidator {

    // Magyar betűket, kötőjelet és szóközt engedélyez, 2–50 karakter hosszúságban.
    private static final String NAME_REGEX = "^[a-zA-ZáéíóöőúüűÁÉÍÓÖŐÚÜŰ\\-\\s]{2,50}$";
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    // Elfogadja a +36... és 06... formátumokat (szóközök és kötőjelek eltávolítása után).
    private static final String PHONE_REGEX = "^(\\+36|06)[0-9]{8,9}$";

    /**
     * A foglalási űrlap (Lefoglalas.fxml) összes mezőjének ellenőrzése mentés előtt.
     */
    public void validateBookingForm(String fullName, String email, String phone, String paymentMethod) {
        splitFullName(fullName);
        validateEmail(email);
        validatePhone(phone);
        validatePaymentMethod(paymentMethod);
    }

    /**
     * A foglalási űrlapon egyben megadott nevet (pl. "Minta Márton") vezetéknévre és keresztnévre bontja,
     * és mindkét részt ellenőrzi.
     *
     * @return kételemű tömb: [0] = vezetéknév, [1] = keresztnév
     */
    public String[] splitFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("A nev megadasa kotelezo.");
        }

        String[] parts = fullName.trim().split("\\s+", 2);
        if (parts.length < 2) {
            throw new IllegalArgumentException("A vezetek- es keresztnev megadasa is kotelezo.");
        }

        String lastName = parts[0];
        String firstName = parts[1];

        validateName(lastName, "Vezeteknev");
        validateName(firstName, "Keresztnev");

        return new String[]{lastName, firstName};
    }

    public void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Az e-mail cim megadasa kotelezo.");
        }
        if (!email.trim().matches(EMAIL_REGEX)) {
            throw new IllegalArgumentException("Ervenytelen e-mail cim formatum.");
        }
    }

    public void validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("A telefonszam megadasa kotelezo.");
        }
        String normalized = phone.replaceAll("[\\s\\-()]", "");
        if (!normalized.matches(PHONE_REGEX)) {
            throw new IllegalArgumentException("Ervenytelen telefonszam! Magyar formatumot adj meg (pl. +36 70 123 4567 vagy 06701234567).");
        }
    }

    public void validatePaymentMethod(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            throw new IllegalArgumentException("A fizetesi mod kivalasztasa kotelezo.");
        }
    }

    /**
     * Meglévő Customer entitás ellenőrzése.
     */
    public void validate(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Az ugyfel objektum nem lehet null.");
        }

        validateName(customer.getFirstName(), "Keresztnev");
        validateName(customer.getLastName(), "Vezeteknev");

        if (customer.getMail() != null && !customer.getMail().trim().isEmpty()) {
            validateEmail(customer.getMail());
        }
        if (customer.getDiscount() == null) {
            throw new IllegalArgumentException("A kedvezmeny tipusa nem lehet null.");
        }
    }

    private void validateName(String name, String fieldName) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " megadasa kotelezo.");
        }

        String trimmedName = name.trim();

        if (!trimmedName.matches(NAME_REGEX)) {
            throw new IllegalArgumentException(
                    fieldName + " ervenytelen! Csak betuket tartalmazhat, es 2-50 karakter hosszu kell legyen."
            );
        }
    }
}