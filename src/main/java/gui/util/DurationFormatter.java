package gui.util;

public final class DurationFormatter {

    //Formatira trajanje iz minuta u oblik "Xh Ymin"
    public static String formatDuration(int totalMinutes) {
        int h = totalMinutes / 60;
        int m = totalMinutes % 60;
        if (h == 0) return m + "min";
        if (m == 0) return h + "h";
        return h + "h " + m + "min";
    }
}