package model;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Predstavlja jednu rutu kao niz segmenata (Departure).
 * Računa ukupnu cijenu (suma segmenata), ukupan broj presjedanja
 * i čuva vrijeme dolaska i trajanje u minutama.
 */
public class Route {

    private final List<Departure> segments;
    private final int totalMinutes;
    private final int totalPrice;
    private final int numOfTransfers;
    private final LocalTime arrivalTime;

    /**
     * Kreira rutu na osnovu segmenata.
     *
     * @param segments lista segmenata (polazaka) koji čine rutu
     * @param totalMinutes ukupno vrijeme putovanja u minutama (računa algoritam)
     * @param arrivalTime vrijeme dolaska na krajnju destinaciju
     */
    public Route(List<Departure> segments, int totalMinutes, LocalTime arrivalTime) {
        if (segments == null) {
            this.segments = new ArrayList<>();
        } else {
            this.segments = new ArrayList<>(segments);
        }

        if (this.segments.isEmpty()) {
            this.totalPrice = 0;
            this.totalMinutes = 0;
            this.arrivalTime = null;
            this.numOfTransfers = 0;
            return;
        }

        int sumPrice = 0;
        for (Departure d : this.segments) {
            sumPrice += d.getPrice();
        }
        this.totalPrice = sumPrice;

        this.numOfTransfers = this.segments.size() - 1;

        this.totalMinutes = totalMinutes;
        this.arrivalTime = arrivalTime;
    }

    /**
     * Vraća nepromjenjivu kopiju segmenata rute.
     * @return immutable lista segmenata
     */
    public List<Departure> getSegments() {
        return List.copyOf(segments);
    }

    /** @return broj presjedanja (broj segmenata - 1) */
    public int getNumOfTransfers() {
        return numOfTransfers;
    }

    /** @return vrijeme dolaska */
    public LocalTime getArrivalTime() {
        return arrivalTime;
    }
    /** @return ukupno trajanje rute u minutama */
    public int getTotalMinutes() {
        return totalMinutes;
    }

    /** @return ukupna cijena rute */
    public int getTotalPrice() {
        return totalPrice;
    }

    /** @return tekstualni prikaz rute */
    @Override
    public String toString() {
        if(segments.isEmpty()) return "Route: empty!";
        StringBuilder sb = new StringBuilder();
        sb.append("Route [segments=").append(segments.size()).append(", total minutes=").append(totalMinutes)
                .append(", total price=").append(totalPrice).append(", num of transfers=").append(numOfTransfers)
                .append("] \n");
        int i = 1;
        for(Departure d: this.segments) {
            sb.append(i++).append(". ").append(d.getFrom()).append("->").append(d.getTo())
                    .append("[type(").append(d.getType()).append(") , ").append(d.getDepartureTime())
                    .append("->").append(d.getArrivalTime()).append(", price=").append(d.getPrice()).append("] \n");
        }

        return sb.toString();

    }
}
