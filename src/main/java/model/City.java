package model;

import static model.helper.StationNaming.*;

/**
 * Grad u matrici (državi), sa koordinatama (x,y).
 * Svaki grad posjeduje autobusku i željezničku stanicu.
 */
public class City {

    private final int x;
    private final int y;
    private final BusStation busStation;
    private final TrainStation trainStation;

    /**
     * Kreira grad sa pripadajućim stanicama.
     * @param x red u matrici
     * @param y kolona u matrici
     */
    public City(int x, int y) {
        this.x = x;
        this.y = y;
        this.busStation = new BusStation(x,y);
        this.trainStation = new TrainStation(x,y);
    }

    /** @return x koordinata grada */
    public int getX() {
        return x;
    }

    /** @return y koordinata grada */
    public int getY() {
        return y;
    }

    /** @return autobuska stanica grada */
    public BusStation getBusStation() {
        return busStation;
    }

    /** @return željeznička stanica grada */
    public TrainStation getTrainStation() {
        return trainStation;
    }

    /**
     * Naziv grada u obliku "G_x_y".
     * @return ime grada
     */
    public String getName() {
        return cityName(x,y);
    }

    /** @return ime grada (isto što i getName()) */
    @Override
    public String toString() {
        return getName();
    }
}
