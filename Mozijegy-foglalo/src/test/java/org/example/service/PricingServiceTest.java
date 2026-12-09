package org.example.service;

import org.example.Discount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PricingServiceTest {

    private PricingService pricingService;

    @BeforeEach
    void setUp() {
        pricingService = new PricingService();
    }

    @Test
    @DisplayName("Normál vagy null kedvezmény esetén a teljes 2500 Ft-os alapárat adja vissza")
    void calculateUnitPrice_FullPriceWhenNoneOrNull() {
        assertEquals(2500, pricingService.calculateUnitPrice(Discount.none));
        assertEquals(2500, pricingService.calculateUnitPrice(null));
    }

    @Test
    @DisplayName("Diák kedvezmény esetén 20%-kal csökkentett árat (2000 Ft) számol")
    void calculateUnitPrice_AppliesStudentDiscount() {
        assertEquals(2000, pricingService.calculateUnitPrice(Discount.student));
    }

    @Test
    @DisplayName("Nyugdíjas (elderly) kedvezmény esetén 25%-kal csökkentett árat (1875 Ft) számol")
    void calculateUnitPrice_AppliesElderlyDiscount() {
        assertEquals(1875, pricingService.calculateUnitPrice(Discount.elderly));
    }

    @Test
    @DisplayName("Gyerek (child) kedvezmény esetén 50%-kal csökkentett árat (1250 Ft) számol")
    void calculateUnitPrice_AppliesChildDiscount() {
        assertEquals(1250, pricingService.calculateUnitPrice(Discount.child));
    }

    @Test
    @DisplayName("Több jegy esetén helyesen szorozza fel a kedvezményes egységárat")
    void calculateTotalPrice_MultipliesUnitPriceByTicketCount() {
        assertEquals(0, pricingService.calculateTotalPrice(0, Discount.none));
        assertEquals(7500, pricingService.calculateTotalPrice(3, Discount.none));
        assertEquals(4000, pricingService.calculateTotalPrice(2, Discount.student));
        assertEquals(3750, pricingService.calculateTotalPrice(2, Discount.elderly));
        assertEquals(3750, pricingService.calculateTotalPrice(3, Discount.child));
    }

    @Test
    @DisplayName("Negatív jegyszám esetén IllegalArgumentException-t dob")
    void calculateTotalPrice_ThrowsExceptionForNegativeTicketCount() {
        assertThrows(IllegalArgumentException.class, () ->
                pricingService.calculateTotalPrice(-1, Discount.none));
    }

    @Test
    @DisplayName("Egyszerre diák és nyugdíjas státusz esetén kivételt dob")
    void calculateTicketPrice_ThrowsExceptionWhenBothStudentAndElderly() {
        assertThrows(IllegalArgumentException.class, () ->
                pricingService.calculateTicketPrice(true, true));
    }
}