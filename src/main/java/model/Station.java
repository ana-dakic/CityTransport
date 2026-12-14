package model;
import java.util.List;
import java.util.ArrayList;


/**
 * Apstraktna stanica u gradu (čvor u grafu).
 * Ima koordinate (x,y), tip (BUS/TRAIN) i listu polazaka koji kreću sa nje.
 */
public abstract class Station {

    protected final int x;
    protected final int y;
    protected final StationType type;
    protected final List<Departure> departures = new ArrayList<>();

    /**
     * Kreira stanicu na proslijeđenim koordinatama.
     *
     * @param x red u matrici
     * @param y kolona u matrici
     * @param type tip stanice
     */
    public Station(int x, int y, StationType type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    /**
     * Dodaje polazak na stanicu (ako nije null).
     * @param d polazak koji kreće sa ove stanice
     */
    public void addDeparture(Departure d) {
        if(d != null) departures.add(d);
    }

    /** @return x koordinata stanice */
    public int getX() {
        return x;
    }

    /** @return y koordinata stanice */
    public int getY() {
        return y;
    }


    /** @return tip stanice */
    public StationType getType() {
        return type;
    }

    /**
     * Vraća nepromjenjivu kopiju liste polazaka.
     */
    public List<Departure> getDepartures () {
        return List.copyOf(departures);
    }


    /**
     * Naziv stanice ("A_x_y" ili "Z_x_y").
     * @return ime stanice u dogovorenom obliku.
     */
    public abstract String getName();

    /** @return ime stanice (isto što i getName()) */
    @Override
    public String toString() {
        return getName();
    }

}
