package algorithm;
import java.util.Objects;

/**
 * Predstavlja jedno stanje tokom pretrage rute.
 * Stanje opisuje gdje se trenutno nalazimo, kao i vrijeme putovanja,
 * cijenu i broj segmenata do tog stanja.
 */
public final class State {

    /** Trenutna stanica na kojoj se nalazimo. */
    public final String station;

    /** Ukupno trajanje putovanja do ovog stanja (u minutama). */
    public final int totalMinutes;

    /** Ukupna cijena putovanja do ovog stanja. */
    public final int totalPrice;

    /** Broj segmenata vožnje do ovog stanja. */
    public final int segments;

    /** Vrijeme dolaska na stanicu u minutama od početka dana. */
    public final int currentTimeMinutes;

    /** Minimalno vrijeme čekanja prije sljedećeg polaska. */
    public final int minTransferTime;

    /** Znak da li je putovanje već započelo. */
    public final boolean started;

    /**
     * Kreira novo stanje putovanja.
     *
     * @param station trenutna stanica
     * @param totalMinutes ukupno vrijeme putovanja
     * @param totalPrice ukupna cijena putovanja
     * @param segments broj segmenata vožnje
     * @param currentTimeMinutes vrijeme dolaska (u minutama)
     * @param minTransferTime minimalno vrijeme čekanja prije sljedećeg polaska
     * @param started da li je putovanje započelo
     */
    public State(String station,
                 int totalMinutes,
                 int totalPrice,
                 int segments,
                 int currentTimeMinutes,
                 int minTransferTime,
                 boolean started) {
        this.station = station;
        this.totalMinutes = totalMinutes;
        this.totalPrice = totalPrice;
        this.segments = segments;
        this.currentTimeMinutes = currentTimeMinutes;
        this.minTransferTime = minTransferTime;
        this.started = started;
    }

    /**
     * Vraća broj presjedanja.
     *
     * @return broj presjedanja
     */
    public int transfers() {
        return Math.max(0, segments - 1);
    }

    // equals i hashCode su definisani kako bi se State mogao koristiti
    // u mapama i listama za poređenje i uklanjanje duplikata
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof State s)) return false;
        return totalMinutes == s.totalMinutes
                && totalPrice == s.totalPrice
                && segments == s.segments
                && currentTimeMinutes == s.currentTimeMinutes
                && minTransferTime == s.minTransferTime
                && started == s.started
                && station.equals(s.station);
    }

    @Override
    public int hashCode() {
        return Objects.hash(station, totalMinutes, totalPrice, segments, currentTimeMinutes, minTransferTime, started);
    }
}
