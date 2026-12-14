package model;
import static model.helper.StationNaming.*;

/**
 * Željeznička stanica u gradu.
 * Naziv stanice je u obliku "Z_x_y".
 */
public class TrainStation extends Station {

    /**
     * Kreira željezničku stanicu na proslijeđenim koordinatama.
     *
     * @param x red u matrici
     * @param y kolona u matrici
     */
    public TrainStation(int x, int y) {
        super(x, y, StationType.TRAIN_STATION);
    }

    /** @return ime željezničke stanice ("Z_x_y") */
    @Override
    public String getName() {
        return trainStationName(x, y);
    }
}
