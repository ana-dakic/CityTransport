package gui;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import model.Route;
import gui.util.DurationFormatter;

/**
 * Pomoćna klasa za prikaz reda u Top 5 tabeli.
 * <p>
 * Čuva rutu i podatke koji se prikazuju u tabeli (vrijeme, cijena i broj presjedanja).
 */
public class TopRouteRow {
    private final Route route;

    private final SimpleStringProperty vrijeme = new SimpleStringProperty();
    private final SimpleIntegerProperty cijena = new SimpleIntegerProperty();
    private final SimpleIntegerProperty presjedanja = new SimpleIntegerProperty();


    /**
     * Kreira red tabele na osnovu zadate rute.
     *
     * @param r ruta čiji se podaci prikazuju u tabeli
     */
    public TopRouteRow(Route r) {
        this.route = r;
        this.vrijeme.set(DurationFormatter.formatDuration(r.getTotalMinutes()));
        this.cijena.set(r.getTotalPrice());
        this.presjedanja.set(r.getNumOfTransfers());
    }

    /**
     * Vraća rutu povezanu sa ovim redom tabele.
     *
     * @return ruta
     */
    public Route getRoute() { return route; }

    /**
     * Vraća ukupno vrijeme trajanja rute
     *
     * @return vrijeme trajanja rute
     */
    public String getVrijeme() { return vrijeme.get(); }

    /**
     * Vraća ukupnu cijenu rute.
     *
     * @return cijena rute
     */
    public int getCijena() { return cijena.get(); }

    /**
     * Vraća broj presjedanja na ruti.
     *
     * @return broj presjedanja
     */
    public int getPresjedanja() { return presjedanja.get(); }


}
