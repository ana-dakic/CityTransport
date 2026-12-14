package model;

import java.util.List;

/**
 * DTO model za podatke učitane iz JSON fajla generatora.
 * Sadrži mapu države, listu stanica i listu polazaka.
 */
public class TransportData {

    /** Mapa države kao matrica. */
    public String[][] countryMap;

    /** Lista stanica za svaki grad (autobuske i željezničke). */
    public List<StationDTO> stations;

    /** Lista svih polazaka između stanica. */
    public List<DepartureDTO> departures;

    /**
     * DTO koji opisuje stanice jednog grada.
     * city je ime grada (npr. "G_x_y"), a busStation/trainStation su nazivi stanica (npr. "A_x_y", "Z_x_y").
     */
    public static class StationDTO {
        public String city;        // "G_x_y"
        public String busStation;  // "A_x_y"
        public String trainStation;// "Z_x_y"
    }

    /**
     * DTO koji opisuje jedan polazak (granu) između stanica.
     * Imamo tip prevoza ("autobus" ili "voz"),polazište, odredište, vrijeme polaska, trajanje, cijena i minTransferTime.
     */
    public static class DepartureDTO {
        public String type;
        public String from;
        public String to;
        public String departureTime;
        public int duration;
        public int price;
        public int minTransferTime;
    }
}
