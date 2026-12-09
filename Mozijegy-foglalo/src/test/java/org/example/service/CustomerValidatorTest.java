package org.example.service;

import org.example.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerValidatorTest {

    private CustomerValidator validator;
    private Customer validCustomer;

    @BeforeEach
    void setUp() {
        validator = new CustomerValidator();
        validCustomer = new Customer();
        validCustomer.setFirstName("Béla");
        validCustomer.setLastName("Kovács");
    }

    @Test
    @DisplayName("Helyesen megadott ügyfeleknek hiba nélkül át kell mennie")
    void testValidCustomerPasses() {
        assertDoesNotThrow(() -> validator.validate(validCustomer));
    }

    @Test
    @DisplayName("Üres customer object esetén IllegalArgumentException(Az ugyfel objektum nem lehet null.)")
    void testNullCustomerThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                validator.validate(null)
        );
        assertEquals("Az ugyfel objektum nem lehet null.", exception.getMessage());
    }

    @Test
    @DisplayName("Üres vagy whitespace-el kezdődő nevek esetén IllegalArgumentException")
    void testEmptyFirstNameThrowsException() {
        validCustomer.setFirstName("   ");
        assertThrows(IllegalArgumentException.class, () -> validator.validate(validCustomer));
    }

    @Test
    @DisplayName("Ha számokat tartalmaz a keresztnév akkor IllegalArgumentException")
    void testFirstNameWithNumbersThrowsException() {
        validCustomer.setFirstName("Bela123");
        assertThrows(IllegalArgumentException.class, () -> validator.validate(validCustomer));
    }

    @Test
    @DisplayName("Túl rövid vezetéknév esetén IllegalArgumentException")
    void testTooShortLastNameThrowsException() {
        validCustomer.setLastName("K");
        assertThrows(IllegalArgumentException.class, () -> validator.validate(validCustomer));
    }

    @Test
    @DisplayName("Kötőjeles nevek esetén (pl. Kiss-Nagy) hiba nélkül le kell hogy fusson")
    void testHyphenatedNamePasses() {
        validCustomer.setLastName("Kiss-Nagy");
        assertDoesNotThrow(() -> validator.validate(validCustomer));
    }

    @Test
    @DisplayName("Teljes név helyes szétválasztása vezetéknévre és keresztnévre")
    void testSplitFullNamePasses() {
        String[] parts = validator.splitFullName("  Minta   Márton István ");
        assertEquals("Minta", parts[0]);
        assertEquals("Márton István", parts[1]);
    }

    @Test
    @DisplayName("Egyetlen szóból álló név esetén kivételt dob")
    void testSingleWordFullNameThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> validator.splitFullName("Márton"));
        assertThrows(IllegalArgumentException.class, () -> validator.splitFullName("   "));
        assertThrows(IllegalArgumentException.class, () -> validator.splitFullName(null));
    }

    @Test
    @DisplayName("Érvényes és érvénytelen e-mail címek ellenőrzése")
    void testEmailValidation() {
        assertDoesNotThrow(() -> validator.validateEmail("mintamarton@mail.com"));
        assertDoesNotThrow(() -> validator.validateEmail("kiss.anna+mozi@gmail.hu"));

        assertThrows(IllegalArgumentException.class, () -> validator.validateEmail(null));
        assertThrows(IllegalArgumentException.class, () -> validator.validateEmail(""));
        assertThrows(IllegalArgumentException.class, () -> validator.validateEmail("hibas-email.hu"));
        assertThrows(IllegalArgumentException.class, () -> validator.validateEmail("nev@domain"));
    }

    @Test
    @DisplayName("Érvényes és érvénytelen magyar telefonszámok ellenőrzése")
    void testPhoneValidation() {
        assertDoesNotThrow(() -> validator.validatePhone("+36 70 123 4567"));
        assertDoesNotThrow(() -> validator.validatePhone("06301234567"));
        assertDoesNotThrow(() -> validator.validatePhone("+36-1-234-5678"));

        assertThrows(IllegalArgumentException.class, () -> validator.validatePhone(null));
        assertThrows(IllegalArgumentException.class, () -> validator.validatePhone("12345"));
        assertThrows(IllegalArgumentException.class, () -> validator.validatePhone("+44 7911 123456"));
    }

    @Test
    @DisplayName("Fizetési mód nem lehet null vagy üres")
    void testPaymentMethodValidation() {
        assertDoesNotThrow(() -> validator.validatePaymentMethod("Bankkártya"));

        assertThrows(IllegalArgumentException.class, () -> validator.validatePaymentMethod(null));
        assertThrows(IllegalArgumentException.class, () -> validator.validatePaymentMethod("   "));
    }

    @Test
    @DisplayName("Teljes foglalási űrlap validációja érvényes adatokkal hiba nélkül lefut")
    void testValidateBookingFormPasses() {
        assertDoesNotThrow(() -> validator.validateBookingForm(
                "Minta Márton",
                "mintamarton@mail.com",
                "+36 70 123 4567",
                "Bankkártya"
        ));
    }
}