package org.example.controllers;

import org.example.model.Screening;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * A foglalás pillanatnyi állapota, amit a képernyők egymásnak átadnak:
 * a kiválasztott vetítés (film, terem, időpont) és a bekattintott székek.
 * Így a "Vissza" gomb után a terem képernyő ugyanúgy jelenik meg, ahogy elhagytuk.
 */
public class FoglalasAllapot {

    /**
     * Egy szék helye a teremben: a sor és az oszlop sorszáma (0-tól számolva).
     *
     * @param sor    a sor sorszáma
     * @param oszlop a szék sorszáma a soron belül
     */
    public record Szek(int sor, int oszlop) {
    }

    private final Screening vetites;
    private final Set<Szek> szekek;

    public FoglalasAllapot(Screening vetites, Set<Szek> szekek) {
        this.vetites = vetites;
        this.szekek = new LinkedHashSet<>(szekek);
    }

    public Screening getVetites() {
        return vetites;
    }

    public Set<Szek> getSzekek() {
        return Collections.unmodifiableSet(szekek);
    }

    public int getSzekekSzama() {
        return szekek.size();
    }
}
