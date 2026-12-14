package gui;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import model.Departure;

/**
 * Pomoćna klasa za prikaz jednog reda (segmenta) rute u tabeli.
 * <p>
 * Iz objekta Departure uzima podatke koji se prikazuju u tabeli
 * (polazak, dolazak, tip i cijena).
 */
public class RouteRow {

    private final SimpleStringProperty polazak = new SimpleStringProperty();
    private final SimpleStringProperty dolazak = new SimpleStringProperty();
    private final SimpleStringProperty tip = new SimpleStringProperty();
    private final SimpleIntegerProperty cijena = new SimpleIntegerProperty();

    /**
     * Kreira red tabele na osnovu poslatog segmenta rute.
     *
     * @param d segment rute koji se prikazuje
     */
    public RouteRow(Departure d) {

        this.polazak.set(d.getFrom() + " (" + d.getDepartureTime() + ")");
        this.dolazak.set(d.getTo() + " (" + d.getArrivalTime() + ")");
        this.tip.set(d.getType().displayName());
        this.cijena.set(d.getPrice());
    }

    /**
     * Vraća informaciju o polaznoj stanici i vremenu polaska.
     *
     * @return polazak
     */
    public String getPolazak() { return polazak.get(); }

    /**
     * Vraća informaciju o odredišnom gradu i vremenu dolaska.
     *
     * @return dolazak
     */
    public String getDolazak() { return dolazak.get(); }

    /**
     * Vraća tip prevoza za dati segment rute.
     *
     * @return tip prevoza
     */
    public String getTip() { return tip.get(); }

    /**
     * Vraća cijenu karte za dati segment rute.
     *
     * @return cijena karte
     */
    public int getCijena() { return cijena.get(); }
}
