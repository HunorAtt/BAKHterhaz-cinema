package org.example.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Egy film (a FXMLFilmValaszto.fxml-ben látható adatok). */
@Entity
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String title;
    /** pl. 151 */
    private int durationMinutes;
    /** korhatár, pl. 12 */
    private int ageRating;
    /** a plakát fájlneve a kepek mappában, pl. Doom.png */
    private String posterFile;

    public Movie() {
    }

    public Movie(String title, int durationMinutes, int ageRating, String posterFile) {
        this.title = title;
        this.durationMinutes = durationMinutes;
        this.ageRating = ageRating;
        this.posterFile = posterFile;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public int getAgeRating() {
        return ageRating;
    }

    public void setAgeRating(int ageRating) {
        this.ageRating = ageRating;
    }

    public String getPosterFile() {
        return posterFile;
    }

    public void setPosterFile(String posterFile) {
        this.posterFile = posterFile;
    }

    @Override
    public String toString() {
        return "Movie{id=" + id + ", title='" + title + "', durationMinutes=" + durationMinutes
                + ", ageRating=" + ageRating + ", posterFile='" + posterFile + "'}";
    }
}
