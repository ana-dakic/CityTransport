package algorithm;

import java.time.LocalTime;

/**
 * Pomoćna klasa za rad sa vremenom.
 * Služi za pretvaranje LocalTime vrijednosti u minute i obrnuto.
 */
public final class TimeUtil {

    /** Broj minuta u jednom danu. */
    public static final int MINUTES_IN_DAY = 1440;

    private TimeUtil() {}

    /**
     * Pretvara vrijeme u ukupan broj minuta od početka dana.
     *
     * @param time vrijeme
     * @return broj minuta
     */
    public static int toMinutes(LocalTime time) {
        return time.getHour() * 60 + time.getMinute();
    }

    /**
     * Pretvara ukupan broj minuta u LocalTime.
     *
     * @param totalMinutes vrijeme izraženo u minutama
     * @return LocalTime vrijednost
     */
    public static LocalTime minutesToLocalTime(int totalMinutes) {
        int m = totalMinutes % MINUTES_IN_DAY;
        return LocalTime.of(m / 60, m % 60);
    }
}
