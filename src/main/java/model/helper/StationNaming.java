package model.helper;

import model.City;
import model.Country;
import model.Departure;
import model.Station;
import model.StationType;

public final class StationNaming {

    private StationNaming() {}

    public static final String CITY_PREFIX  = "G";
    public static final String BUS_PREFIX   = "A";
    public static final String TRAIN_PREFIX = "Z";

    public static Station stationByName(Country country, String name) {
        if (country == null || name == null) return null;

        String[] s = name.split("_");
        if (s.length != 3) return null;

        int x, y;
        try {
            x = Integer.parseInt(s[1]);
            y = Integer.parseInt(s[2]);
        } catch (NumberFormatException ex) {
            return null;
        }

        City city = country.getCity(x, y);
        if (city == null) return null;

        if (BUS_PREFIX.equals(s[0])) return city.getBusStation();
        if (TRAIN_PREFIX.equals(s[0])) return city.getTrainStation();

        return null;
    }

    public static int[] parseCityName(String city) {
        if (city == null) return null;
        String[] s = city.split("_");
        if (s.length != 3) return null;
        if (!CITY_PREFIX.equals(s[0])) return null;

        try {
            return new int[]{ Integer.parseInt(s[1]), Integer.parseInt(s[2]) };
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static String switchStation(String station) {
        if (station == null) return null;
        String[] s = station.split("_");
        if (s.length != 3) return null;

        int x, y;
        try {
            x = Integer.parseInt(s[1]);
            y = Integer.parseInt(s[2]);
        } catch (NumberFormatException ex) {
            return null;
        }

        if (BUS_PREFIX.equals(s[0])) return trainStationName(x, y);
        if (TRAIN_PREFIX.equals(s[0])) return busStationName(x, y);

        return null;
    }


    public static String destinationStationName(Departure d) {
        if (d == null) return null;

        int[] xy = parseCityName(d.getTo());
        if (xy == null) return null;

        return stationName(d.getType(), xy[0], xy[1]);
    }

    public static String cityName(int x, int y) {
        return CITY_PREFIX + "_" + x + "_" + y;
    }

    public static String busStationName(int x, int y) {
        return BUS_PREFIX + "_" + x + "_" + y;
    }

    public static String trainStationName(int x, int y) {
        return TRAIN_PREFIX + "_" + x + "_" + y;
    }

    public static String stationName(StationType type, int x, int y) {
        if (type == null) return null;
        return (type == StationType.BUS_STATION) ? busStationName(x, y) : trainStationName(x, y);
    }

    public static int[] parseXY(String name) {
        if (name == null) return null;
        String[] s = name.split("_");
        if (s.length != 3) return null;

        try {
            return new int[]{ Integer.parseInt(s[1]), Integer.parseInt(s[2]) };
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    public static boolean isBus(String s)   { return s != null && s.startsWith(BUS_PREFIX + "_"); }
    public static boolean isTrain(String s) { return s != null && s.startsWith(TRAIN_PREFIX + "_"); }

    
}
