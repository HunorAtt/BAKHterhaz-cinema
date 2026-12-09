package org.example.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BookingCodeGeneratorTest {

    private BookingCodeGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new BookingCodeGenerator();
    }

    @Test
    @DisplayName("A generált kód pontosan 8 karakter hosszú és csak az engedélyezett karaktereket tartalmazza")
    void generate_ProducesValid8CharCode() {
        for (int i = 0; i < 50; i++) {
            String code = generator.generate();
            assertNotNull(code);
            assertEquals(8, code.length());
            assertTrue(generator.isValidFormat(code));
            assertFalse(code.contains("0"));
            assertFalse(code.contains("O"));
            assertFalse(code.contains("1"));
            assertFalse(code.contains("I"));
        }
    }

    @Test
    @DisplayName("A generált kódok nem ismétlődnek sorozatos híváskor")
    void generate_ProducesUniqueCodes() {
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            codes.add(generator.generate());
        }
        assertEquals(100, codes.size());
    }

    @Test
    @DisplayName("Az egyedi kódgenerátor újrapróbálkozik, ha az első jelölt már foglalt")
    void generateUnique_RetriesOnCollision() {
        Set<String> takenCodes = new HashSet<>();
        String firstGenerated = generator.generate();
        takenCodes.add(firstGenerated);

        String uniqueCode = generator.generateUnique(takenCodes::contains);
        assertNotNull(uniqueCode);
        assertFalse(takenCodes.contains(uniqueCode));
        assertTrue(generator.isValidFormat(uniqueCode));
    }

    @Test
    @DisplayName("Ha minden próbálkozás foglalt, IllegalStateException-t dob")
    void generateUnique_ThrowsWhenAlwaysColliding() {
        assertThrows(IllegalStateException.class, () ->
                generator.generateUnique(code -> true));
    }

    @Test
    @DisplayName("Formátumellenőrzés elutasítja a hibás hosszúságú vagy tiltott karakteres kódokat")
    void isValidFormat_RejectsInvalidCodes() {
        assertTrue(generator.isValidFormat("ABCD2345"));
        assertFalse(generator.isValidFormat(null));
        assertFalse(generator.isValidFormat("ABC234"));      // túl rövid
        assertFalse(generator.isValidFormat("ABCD23456"));   // túl hosszú
        assertFalse(generator.isValidFormat("ABCD0123"));    // tiltott '0' és '1'
        assertFalse(generator.isValidFormat("abcd2345"));    // kisbetűk
    }
}