package org.example.service;

import org.example.Discount;

public class PricingService {

    public static final int BASE_TICKET_PRICE = 2500;

    private static final double STUDENT_DISCOUNT_RATE = 0.20; // 20%
    private static final double ELDERLY_DISCOUNT_RATE = 0.25; // 25%
    private static final double CHILD_DISCOUNT_RATE = 0.50;   // 50%

    /**
     * Kiszámítja egyetlen jegy árát a megadott kedvezménytípus alapján.
     */
    public int calculateUnitPrice(Discount discount) {
        if (discount == null) {
            return BASE_TICKET_PRICE;
        }

        double multiplier = switch (discount) {
            case none -> 1.0;
            case student -> 1.0 - STUDENT_DISCOUNT_RATE;
            case elderly -> 1.0 - ELDERLY_DISCOUNT_RATE;
            case child -> 1.0 - CHILD_DISCOUNT_RATE;
        };

        return (int) Math.round(BASE_TICKET_PRICE * multiplier);
    }

    /**
     * Kiszámítja a teljes foglalás végösszegét (darabszám × kedvezményes egységár).
     */
    public int calculateTotalPrice(int ticketCount, Discount discount) {
        if (ticketCount < 0) {
            throw new IllegalArgumentException("A jegyek száma nem lehet negatív.");
        }
        if (ticketCount == 0) {
            return 0;
        }
        return ticketCount * calculateUnitPrice(discount);
    }

    /**
     * Segédmetódus logikai flagek alapú árképzéshez.
     */
    public int calculateTicketPrice(boolean isStudent, boolean isElderly) {
        if (isStudent && isElderly) {
            throw new IllegalArgumentException("Egy vásárló nem lehet egyszerre diák és nyugdíjas.");
        }
        if (isStudent) {
            return calculateUnitPrice(Discount.student);
        }
        if (isElderly) {
            return calculateUnitPrice(Discount.elderly);
        }
        return calculateUnitPrice(Discount.none);
    }
}