package model;

/**
 * Tip stanice / prevoza (autobuska ili željeznička).
 */
public enum StationType {
    BUS_STATION,
    TRAIN_STATION;

    /**
     * Parsira tekst iz ulaznih podataka.
     *
     * @param type string iz JSON-a ("autobus" ili "voz")
     * @return odgovarajući StationType
     * @throws IllegalArgumentException ako je type null ili nepoznat
     */
    public static StationType parseStationType(String type) {
        if (type == null)
            throw new IllegalArgumentException("Station type is null");

        if ("autobus".equals(type)) return StationType.BUS_STATION;
        if ("voz".equals(type)) return StationType.TRAIN_STATION;

        throw new IllegalArgumentException("Unknown station type: " + type);
    }

    /**
     * Naziv tipa za prikaz u GUI-u.
     *
     * @return "Autobus" za BUS_STATION, u suprotnom "Voz"
     */
    public String displayName() {
        return this == BUS_STATION ? "Autobus" : "Voz";
    }
}
