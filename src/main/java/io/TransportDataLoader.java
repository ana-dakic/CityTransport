package io;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import model.TransportData;

import java.nio.file.Path;
import java.io.IOException;

/**
 * Učitava transportne podatke iz JSON fajla.
 */
public class TransportDataLoader {
    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    /**
     * Učitava podatke iz JSON fajla i mapira ih u TransportData objekat.
     *
     * @param file putanja do JSON fajla
     * @return učitani TransportData objekat
     * @throws IOException ako dođe do greške pri čitanju fajla
     */
    public TransportData load(Path file) throws IOException {
        return mapper.readValue(file.toFile(), TransportData.class);
    }
}
