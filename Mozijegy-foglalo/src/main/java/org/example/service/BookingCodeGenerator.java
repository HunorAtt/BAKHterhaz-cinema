package org.example.service;

import java.security.SecureRandom;
import java.util.function.Predicate;

public class BookingCodeGenerator {

    public static final String ALLOWED_CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    public static final int CODE_LENGTH = 8;
    private static final int MAX_GENERATION_ATTEMPTS = 100;

    private final SecureRandom random;

    public BookingCodeGenerator() {
        this(new SecureRandom());
    }

    public BookingCodeGenerator(SecureRandom random) {
        if (random == null) {
            throw new IllegalArgumentException("A SecureRandom peldany nem lehet null.");
        }
        this.random = random;
    }

    /**
     * Generál egy 8 karakterből álló, véletlenszerű foglalási kódot.
     */
    public String generate() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(ALLOWED_CHARACTERS.charAt(random.nextInt(ALLOWED_CHARACTERS.length())));
        }
        return code.toString();
    }

    /**
     * Olyan egyedi kódot generál, amelyre az átadott ütközésvizsgáló feltétel (pl. adatbázis-keresés)
     * false értéket ad vissza.
     */
    public String generateUnique(Predicate<String> alreadyExistsCheck) {
        if (alreadyExistsCheck == null) {
            throw new IllegalArgumentException("Az utkozesvizsgalo fuggveny nem lehet null.");
        }

        for (int attempt = 0; attempt < MAX_GENERATION_ATTEMPTS; attempt++) {
            String candidate = generate();
            if (!alreadyExistsCheck.test(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Nem sikerult egyedi foglalasi kodot generalni " + MAX_GENERATION_ATTEMPTS + " probalkozasbol.");
    }

    /**
     * Ellenőrzi, hogy egy foglalási kód megfelel-e a 8 karakteres formátumnak és karakterkészletnek.
     */
    public boolean isValidFormat(String code) {
        if (code == null || code.length() != CODE_LENGTH) {
            return false;
        }
        for (int i = 0; i < code.length(); i++) {
            if (ALLOWED_CHARACTERS.indexOf(code.charAt(i)) < 0) {
                return false;
            }
        }
        return true;
    }
}