package org.example.service;

import org.example.Discount;
import org.example.model.Movie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AgeRatingValidatorTest {

    private AgeRatingValidator validator;

    @BeforeEach
    void setUp() {
        validator = new AgeRatingValidator();
    }

    @Test
    @DisplayName("12-es korhatárú filmre engedélyezett a gyerekjegy")
    void validate_ChildDiscountAllowedFor12RatedMovie() {
        Movie movie12 = new Movie("Bosszúállók: Doctor Doom ébredése", 151, 12, "Doom.png");
        assertDoesNotThrow(() -> validator.validate(movie12, Discount.child));
    }

    @Test
    @DisplayName("16-os korhatárú filmre a gyerekjegy IllegalArgumentException-t dob")
    void validate_ChildDiscountThrowsFor16RatedMovie() {
        Movie movie16 = new Movie("Az éhezők viadala: Az aratás hajnala", 158, 16, "Ehezok.png");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                validator.validate(movie16, Discount.child));
        assertTrue(ex.getMessage().contains("16"));
    }

    @Test
    @DisplayName("18-as korhatárú filmre a gyerekjegy IllegalArgumentException-t dob")
    void validate_ChildDiscountThrowsFor18RatedMovie() {
        Movie movie18 = new Movie("28 évvel később – A csonttemplom", 109, 18, "28evvelkesobb.png");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                validator.validate(movie18, Discount.child));
        assertTrue(ex.getMessage().contains("18"));
    }

    @Test
    @DisplayName("18-as korhatárú filmre normál, diák és nyugdíjas jegy hiba nélkül váltható")
    void validate_NonChildDiscountsAllowedFor18RatedMovie() {
        Movie movie18 = new Movie("28 évvel később – A csonttemplom", 109, 18, "28evvelkesobb.png");
        assertDoesNotThrow(() -> validator.validate(movie18, Discount.none));
        assertDoesNotThrow(() -> validator.validate(movie18, Discount.student));
        assertDoesNotThrow(() -> validator.validate(movie18, Discount.elderly));
        assertDoesNotThrow(() -> validator.validate(movie18, null));
    }

    @Test
    @DisplayName("Null film vagy negatív korhatár esetén kivételt dob")
    void validate_InvalidInputsThrowException() {
        assertThrows(IllegalArgumentException.class, () -> validator.validate(null, Discount.child));
        assertThrows(IllegalArgumentException.class, () -> validator.validate(-1, Discount.none));
    }
}