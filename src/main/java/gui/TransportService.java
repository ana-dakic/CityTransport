package gui;

import io.TransportDataLoader;
import io.TransportDataMapper;
import model.Country;
import model.TransportData;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import static model.helper.StationNaming.*;

/**
 * Servisna klasa zadužena za učitavanje i pripremu transportnih podataka.
 * <p>
 * Omogućava učitavanje podataka iz JSON datoteke i njihovo pretvaranje
 * u objekte koje aplikacija koristi, kao i generisanje liste gradova.
 */
public class TransportService {

    private final TransportDataLoader loader = new TransportDataLoader();

    /**
     * Učitava transportne podatke iz JSON datoteke i priprema mapu koja se
     * koristi u aplikaciji.
     *<p>
     * @param jsonPath putanja do JSON fajla koji se učitava
     * @return učitana mapa države
     * @throws IOException ako dođe do greške prilikom učitavanja fajla
     */
    public Country loadCountry(Path jsonPath) throws IOException {
        TransportData data = loader.load(jsonPath);
        return TransportDataMapper.toCountryModel(data);
    }

    /**
     * Vraća listu naziva svih gradova koji postoje u mapi.
     * <p>
     * @param country mapa države iz koje se uzimaju gradovi
     * @return lista naziva gradova
     */
    public List<String> listCityNames(Country country) {
        List<String> names = new ArrayList<>();
        for (int x = 0; x < country.getN(); x++) {
            for (int y = 0; y < country.getM(); y++) {
                names.add(cityName(x,y));
            }
        }
        return names;
    }
}
