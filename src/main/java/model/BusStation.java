package model;

import static model.helper.StationNaming.*;

/**
 * Autobuska stanica u gradu.
 * Naziv stanice je u obliku "A_x_y".
 */
public class BusStation extends Station{

    /**
     * Kreira autobusku stanicu na proslijeđenim koordinatama.
     *
     * @param x red u matrici
     * @param y kolona u matrici
     */
    public BusStation(int x, int y) {
        super(x, y, StationType.BUS_STATION);
    }

    /** @return ime autobuske stanice ("A_x_y") */
    @Override
    public String getName() {
        return busStationName(x,y);
    }


}
