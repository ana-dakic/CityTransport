package model;

import java.time.LocalTime;

/**
 * Jedan polazak između dvije stanice (grana u grafu).
 * Ima tip prevoza, polazište (stanica) i odredište (grad), vrijeme polaska/dolaska,
 * trajanje, cijenu i minimalno vrijeme čekanja za presjedanje.
 */
public class Departure {

    private final StationType type;
    private final String from;
    private final String to;
    private final LocalTime departureTime;
    private final int durationMinutes;
    private final LocalTime arrivalTime;
    private final int price;
    private final int minWaitingTime;

    /**
     * Kreira polazak.
     *
     * @param type tip prevoza (BUS/TRAIN)
     * @param from polazište (stanica)
     * @param to odredište (grad)
     * @param departureTime vrijeme polaska
     * @param durationMinutes trajanje vožnje u minutama
     * @param price cijena
     * @param minWaitingTime minimalno čekanje (minTransferTime) prije narednog segmenta rute
     */
    public Departure(StationType type, String from, String to, LocalTime departureTime,
                     int durationMinutes, int price, int minWaitingTime) {
        this.type = type;
        this.from = from;
        this.to = to;
        this.departureTime = departureTime;
        this.durationMinutes = durationMinutes;
        this.arrivalTime = departureTime.plusMinutes(durationMinutes);
        this.price = price;
        this.minWaitingTime = minWaitingTime;
    }

    /** @return tip prevoza */
    public StationType getType() {
        return type;
    }

    /** @return naziv početne stanice */
    public String getFrom() {
        return from;
    }

    /** @return naziv odredišnog grada */
    public String getTo() {
        return to;
    }

    /** @return vrijeme polaska */
    public LocalTime getDepartureTime() {
        return departureTime;
    }

    /** @return trajanje vožnje u minutama */
    public int getDurationMinutes() { return durationMinutes; }

    /** @return vrijeme dolaska (departureTime + durationMinutes) */
    public LocalTime getArrivalTime() {
        return arrivalTime;
    }

    /** @return cijena karte */
    public int getPrice() {
        return price;
    }

    /**
     * Minimalno vrijeme čekanja koje se uzima u obzir pri presjedanju na naredni polazak.
     * @return min waiting time u minutama
     */
    public int getMinWaitingTime() {
        return minWaitingTime;
    }

}
