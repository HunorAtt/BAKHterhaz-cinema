package org.example.service;

import org.example.Discount;
import org.example.model.Movie;

public class AgeRatingValidator {

    public static final int MAX_CHILD_ALLOWED_AGE_RATING = 12;

    /**
     * Ellenőrzi, hogy a kiválasztott kedvezménytípus (különösen a gyerekjegy)
     * engedélyezett-e az adott film korhatár-besorolása mellett.
     */
    public void validate(Movie movie, Discount discount) {
        if (movie == null) {
            throw new IllegalArgumentException("A film nem lehet null.");
        }
        validate(movie.getAgeRating(), discount);
    }

    /**
     * Közvetlenül a korhatár száma és a kedvezmény alapján végzi az ellenőrzést.
     */
    public void validate(int ageRating, Discount discount) {
        if (ageRating < 0) {
            throw new IllegalArgumentException("A korhatar nem lehet negativ.");
        }
        if (discount == Discount.child && ageRating > MAX_CHILD_ALLOWED_AGE_RATING) {
            throw new IllegalArgumentException(
                    ageRating + " even aluliaknak nem ajanlott filmre gyerekjegy nem valthato."
            );
        }
    }
}