package gui;

import model.Departure;
import model.Route;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import gui.util.DurationFormatter;

/**
 * Servisna klasa zadužena za upravljanje računima.
 * <p>
 * Omogućava kreiranje tekstualnih računa za kupljene karte, njihovo čuvanje u
 * direktorijumu 'racuni', kao i učitavanje osnovne statistike prodaje
 * (broj prodatih karata i ukupan prihod).
 */
public class ReceiptService {

    private final Path receiptsDir = Paths.get("racuni");
    private static final DateTimeFormatter FILE_TS = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private static final DateTimeFormatter HUMAN_TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Inicijalizuje servis za rad sa računima i obezbjeđuje kreiranje
     * direktorijuma u kojem se računi čuvaju.
     *
     * @throws RuntimeException ako direktorijum za račune nije moguće kreirati
     */
    public ReceiptService() {
        try {
            Files.createDirectories(receiptsDir);
        } catch (IOException e) {
            throw new RuntimeException("Neuspjesno kreiranje foldera 'racuni'!", e);
        }
    }

    /**
     * Kreira i čuva tekstualni račun za izabranu rutu.
     * <p>
     * @param route ruta za koju se generiše račun
     * @param fromCity naziv polaznog grada
     * @param toCity naziv odredišnog grada
     * @throws IOException ako dođe do greške prilikom pisanja u datoteku
     */
    public void saveReceipt(Route route, String fromCity, String toCity) throws IOException {

        LocalDateTime now = LocalDateTime.now();
        String fileName = "racun_" + FILE_TS.format(now) + ".txt";
        Path file = receiptsDir.resolve(fileName);

        try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW)) {

            w.write("RAČUN - CityTransport");
            w.newLine();
            w.write("Datum: " + HUMAN_TS.format(now));
            w.newLine();
            w.write("Relacija: " + fromCity + " -> " + toCity);
            w.newLine();
            w.write("Trajanje: " + DurationFormatter.formatDuration(route.getTotalMinutes()));
            w.newLine();
            w.write("Cijena: " + route.getTotalPrice());
            w.newLine();
            w.newLine();
            w.write("Segmenti rute:");
            w.newLine();

            int i = 1;
            for (Departure d : route.getSegments()) {
                w.write(i++ + ") " + d.getType() + " | " + d.getFrom() + " (" + d.getDepartureTime() + ")"
                        + " -> " + d.getTo() + " (" + d.getArrivalTime() + ")" + " | " + d.getPrice());
                w.newLine();
            }
        }
    }

    /**
     * Učitava statistiku prodaje karata na osnovu postojećih računa.
     * <p>
     * @return objekat ReceiptStats sa statistikom prodaje
     */
    public ReceiptStats readStats() {

        if (!Files.exists(receiptsDir)) {
            return new ReceiptStats(0, 0);
        }

        try (var paths = Files.list(receiptsDir)) {

            List<Path> files = paths
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".txt"))
                    .toList();

            long income = 0;
            for (Path p : files) {
                income += extractPrice(p);
            }

            return new ReceiptStats(files.size(), income);

        } catch (IOException e) {
            return new ReceiptStats(0, 0);
        }
    }

    // Izdvaja cijenu iz linije koja počinje sa "Cijena:"
    private long extractPrice(Path receiptFile) {
        try {
            for (String line : Files.readAllLines(receiptFile, StandardCharsets.UTF_8)) {
                if (line.startsWith("Cijena:")) {
                    String value = line.substring("Cijena:".length()).trim();
                    return Long.parseLong(value);
                }
            }
        } catch (Exception ignored) {}
        return 0;
    }

}
