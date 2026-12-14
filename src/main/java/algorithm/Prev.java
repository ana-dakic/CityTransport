package algorithm;

import model.Departure;

/**
 * Pomoćna klasa koja pamti kako smo došli do određenog stanja.
 * Koristi se za rekonstrukciju rute kada se dođe do cilja.
 */
public final class Prev {

    /** Prethodno stanje u putanji. */
    public final State prevState;

    /** Polazak kojim je ostvareno trenutno stanje (null za transfer). */
    public final Departure via;

    /** Oznaka da li je u pitanju samo transfer između stanica. */
    public final boolean isTransfer;

    /**
     * Kreira objekat za prethodni korak u ruti.
     *
     * @param prevState prethodno stanje
     * @param via polazak kojim smo došlo do ovog stanja
     * @param isTransfer da li je u pitanju transfer između stanica
     */
    public Prev(State prevState, Departure via, boolean isTransfer) {
        this.prevState = prevState;
        this.via = via;
        this.isTransfer = isTransfer;
    }
}
