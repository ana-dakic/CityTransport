package io;

import model.*;
import static model.helper.StationNaming.*;


import java.time.LocalTime;

/**
 * Pomoćna klasa za mapiranje učitanih podataka u objekte koji se koriste u aplikaciji.
 */
public class TransportDataMapper {

    /**
     * Pretvara TransportData objekat u Country objekat.
     *
     * @param data učitani podaci iz JSON fajla
     * @return Country objekat popunjen na osnovu poslatog parametra
     */
    public static Country toCountryModel(TransportData data) {
        int n = data.countryMap.length;
        int m = data.countryMap[0].length;

        Country country = new Country(n, m);

        for(TransportData.DepartureDTO dto: data.departures) {
            StationType type = StationType.parseStationType(dto.type);

            Station fromStation = stationByName(country, dto.from);

            if(fromStation == null) {
                continue;
            }

            LocalTime departureTime = LocalTime.parse(dto.departureTime);
            Departure departure = new Departure(type,dto.from,dto.to, departureTime, dto.duration
            ,dto.price, dto.minTransferTime);

            fromStation.addDeparture(departure);


        }

        return country;

    }
}
