package gui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.City;
import model.Country;
import model.Departure;
import model.Route;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import static model.helper.StationNaming.*;

/**
 * Pomoćna klasa za crtanje transportne mape na JavaFX {@link Canvas}-u.
 * <p>
 * Prikazuje mrežu gradova, stanice (bus/train), veze između susjednih gradova
 * i optimalnu rutu ukoliko postoji.
 */
public class MapDrawer {

    private final Canvas canvas;

    // boje stanica
    private static final Color BUS_COLOR = Color.DODGERBLUE;
    private static final Color TRAIN_COLOR = Color.web("#C3B1E1");

    //padding, sirina i visina celije
    private double pad, cellW, cellH;

    //dimenzije mape
    private int n, m;

    /**
     * Kreira drawer vezan za dati canvas.
     *
     * @param canvas canvas na kojem se crta mapa
     */
    public MapDrawer(Canvas canvas) {
        this.canvas = canvas;
    }

    /**
     * Crta mapu na canvasu.
     * <p>
     * Uvijek crta grid i stanice, a ako je ruta proslijeđena, iscrta i optimalnu rutu.
     *
     * @param country transportna mapa
     * @param fromCity izabrani polazni grad (može biti null)
     * @param toCity izabrani odredišni grad (može biti null)
     * @param route optimalna ruta (može biti null)
     */
    public void draw(Country country, String fromCity, String toCity, Route route) {

        GraphicsContext g = canvas.getGraphicsContext2D();
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        g.clearRect(0, 0, w, h);

        if (country == null) return;

        this.n = country.getN();
        this.m = country.getM();

        this.pad = 28;
        this.cellW = (w - 2 * pad) / Math.max(1, m);
        this.cellH = (h - 2 * pad) / Math.max(1, n);

        // Crtanje mreze gradova i njihovih naziva
        g.setStroke(Color.DARKGRAY);
        g.setLineWidth(1);

        for (int x = 0; x < n; x++) {
            for (int y = 0; y < m; y++) {

                double boxX = pad + y * cellW;
                double boxY = pad + x * cellH;
                g.strokeRect(boxX, boxY, cellW, cellH);

                if (cellW >= 45 && cellH >= 30) {
                    g.setFill(Color.BLACK);
                    g.fillText(cityName(x, y), boxX + 6, boxY + 14);
                }
            }
        }

        //prikupljanje usmjerenih veza neighbor-a(bus i train odvojeno)
        Set<String> busEdges = new HashSet<>();
        Set<String> trainEdges = new HashSet<>();
        for (int x = 0; x < n; x++) {
            for (int y = 0; y < m; y++) {
                City city = country.getCity(x, y);
                if (city == null) continue;

                addNeighborEdges(city.getBusStation().getDepartures(), busEdges);
                addNeighborEdges(city.getTrainStation().getDepartures(), trainEdges);
            }
        }

        // Crtanje veza
        g.setGlobalAlpha(0.22); //prozirnost
        if (cellW >= 45 && cellH >= 30) {
            drawDirectedNeighborEdges(g, busEdges, BUS_COLOR, -4);
            drawDirectedNeighborEdges(g, trainEdges, TRAIN_COLOR, +3);
        }

        g.setGlobalAlpha(1.0);

        //Optimalna ruta
        if (route != null && route.getSegments() != null && !route.getSegments().isEmpty()) {

            List<Departure> segs = route.getSegments();

            for (int i = 0; i < segs.size(); i++) {
                Departure d = segs.get(i);
                if (d == null) continue;

                String from = d.getFrom(); // A_x_y ili Z_x_y
                String to = d.getTo(); // G_x_y

                int[] a = parseXY(from);
                int[] b = parseXY(to);

                if (a == null || b == null) continue;

                boolean busMove = isBus(from);
                boolean trainMove =isTrain(from);

                //Odredjujemo koordinate
                double[] p1 = busMove ? busPoint(a[0], a[1]) : trainPoint(a[0], a[1]);
                double[] p2 = busMove ? busPoint(b[0], b[1]) : trainPoint(b[0], b[1]);

                Set<String> edges = busMove ? busEdges : trainEdges;
                double baseOffset = busMove ? -4 : +3;

                //Ako postoji reverse, koristimo offset
                String rev = b[0] + "," + b[1] + "->" + a[0] + "," + a[1];
                double localOffset = edges.contains(rev) ? baseOffset : 0;

                double[] line = offsetLine(p1[0], p1[1], p2[0], p2[1], localOffset);
                double[] trimmed = trimLine(line[0], line[1], line[2], line[3], 10);

                g.setStroke(Color.RED);
                g.setLineWidth(4);
                g.strokeLine(trimmed[0], trimmed[1], trimmed[2], trimmed[3]);

                //Strelicu crtamo samo ako je kraj pravca
                boolean drawArrowHere = true;

                // ako postoji sljedeci segment
                if (i + 1 < segs.size()) {
                    Departure next = segs.get(i + 1);

                    if (next != null) {
                        int[] n = parseXY(next.getTo());

                        //ako nastavljamo pravac nema strelice
                        if (n != null) {
                            if ((a[0] == b[0] && b[0] == n[0]) || (a[1] == b[1] && b[1] == n[1])){
                                drawArrowHere = false;
                            }
                        }
                    }
                }

                if (drawArrowHere) {
                    g.setLineWidth(3);
                    drawArrow(g, trimmed[0], trimmed[1], trimmed[2], trimmed[3]);
                }

                // Transfer BUS-VOZ:
                if (i + 1 < segs.size()) {
                    Departure next = segs.get(i + 1);
                    if (next != null) {
                        String nextFrom = next.getFrom(); // A_ ili Z_
                        if (nextFrom != null) {
                            boolean nextBus = isBus(nextFrom);
                            boolean nextTrain = isTrain(nextFrom);

                            // transfer ako se tip promijeni
                            if ((busMove && nextTrain) || (trainMove && nextBus)) {
                                int[] c = parseXY(nextFrom);
                                if (c != null) {
                                    //za transfer mora biti isti grad
                                    if (b[0] == c[0] && b[1] == c[1]) {
                                        double[] pb = busPoint(b[0], b[1]);
                                        double[] pt = trainPoint(b[0], b[1]);
                                        drawTransfer(g, pb[0], pb[1], pt[0], pt[1]);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }


        double baseR = 6;

        for (int x = 0; x < n; x++) {
            for (int y = 0; y < m; y++) {
                String cityName = cityName(x, y);
                boolean isFrom = fromCity != null && fromCity.equals(cityName);
                boolean isTo = toCity != null && toCity.equals(cityName);

                //Veći krugovi ako su from ili to
                double r = (isFrom || isTo) ? 9 : baseR;

                // Bus
                double[] pb = busPoint(x, y);
                g.setFill(BUS_COLOR);
                g.fillOval(pb[0] - r, pb[1] - r, 2 * r, 2 * r);

                // Train
                double[] pt = trainPoint(x, y);
                g.setFill(TRAIN_COLOR);
                g.fillOval(pt[0] - r, pt[1] - r, 2 * r, 2 * r);

               // Okvir oko from/to gradova
                if (isFrom || isTo) {
                    double boxX = pad + y * cellW;
                    double boxY = pad + x * cellH;
                    g.setStroke(isFrom ? Color.GREEN : Color.RED);
                    g.setLineWidth(2);
                    g.strokeRect(boxX + 1.5, boxY + 1.5, cellW - 3, cellH - 3);
                    g.setLineWidth(1);
                    g.setStroke(Color.DARKGRAY);
                }
            }
        }
    }

    /**
     * Na osnovu koordinata klika vraća naziv grada u formatu "G_x_y" ako je klik unutar grida.
     *
     * @param mouseX x koordinata klika
     * @param mouseY y koordinata klika
     * @return naziv grada ili null ako je klik van mape
     */
    public String pickCity(double mouseX, double mouseY) {
        double gx = mouseX - pad;
        double gy = mouseY - pad;
        if (gx < 0 || gy < 0) return null;

        int col = (int) (gx / cellW);
        int row = (int) (gy / cellH);

        if (row < 0 || row >= n || col < 0 || col >= m) return null;

        return cityName(row, col);
    }

    /**
     * Dodaje veze izmedju susjednih stanica u skup.
     *
     * @param departures lista polazaka sa jedne stanice
     * @param set skup u koji se dodaju veze
     */
    private void addNeighborEdges(List<Departure> departures, Set<String> set) {
        if (departures == null) return;
        for (Departure d : departures) {
            if (d == null) continue;

            int[] a = parseXY(d.getFrom());
            int[] b = parseXY(d.getTo());

            if (a == null || b == null) continue;

            if (isNeighbor(a[0], a[1], b[0], b[1])) {
                set.add(a[0] + "," + a[1] + "->" + b[0] + "," + b[1]);
            }
        }
    }

    /**
     * Crta usmjerene veze izmedju susjednih stanica.
     *
     * @param g grafički kontekst
     * @param edges skup veza
     * @param color boja linija
     * @param offset pomjeraj (koristi se kada postoji veza u oba smjera)
     */
    private void drawDirectedNeighborEdges(GraphicsContext g, Set<String> edges, Color color, double offset) {
        g.setStroke(color);
        g.setLineWidth(1.6);

        for (String e : edges) {
            // format veze u skupu : "x1,y1->x2,y2"
            String[] parts = e.split("->");
            String[] a = parts[0].split(",");
            String[] b = parts[1].split(",");

            int x1 = Integer.parseInt(a[0]);
            int y1 = Integer.parseInt(a[1]);
            int x2 = Integer.parseInt(b[0]);
            int y2 = Integer.parseInt(b[1]);

            double[] pStart = (offset < 0) ? busPoint(x1, y1) : trainPoint(x1, y1);
            double[] pEnd = (offset < 0) ? busPoint(x2, y2) : trainPoint(x2, y2);

            // ako postoji i reverse, pomjeri za offset da se vide oba smjera
            boolean hasReverse = edges.contains(x2 + "," + y2 + "->" + x1 + "," + y1);
            double localOffset = hasReverse ? offset : 0;

            double[] line = offsetLine(pStart[0], pStart[1], pEnd[0], pEnd[1], localOffset);
            double[] trimmed = trimLine(line[0], line[1], line[2], line[3], 10);

            g.strokeLine(trimmed[0], trimmed[1], trimmed[2], trimmed[3]);
            drawArrow(g, trimmed[0], trimmed[1], trimmed[2], trimmed[3]);
        }
    }

    /**
     *Računa koordinate tačke autobuske stanice odredjenog grada.
     *
     * @param x red u kom se grad nalazi
     * @param y kolona u kojoj se grad nalazi
     * @return (x,y) koordinate na mapi
     */
    private double[] busPoint(int x, int y) {
        return new double[]{
                pad + y * cellW + cellW * 0.5,
                pad + x * cellH + cellH * 0.30
        };
    }

    /**
     *Računa koordinate tačke željezničke stanice odredjenog grada.
     *
     * @param x red u kom se grad nalazi
     * @param y kolona u kojoj se grad nalazi
     * @return (x,y) koordinate na mapi
     */
    private double[] trainPoint(int x, int y) {
        return new double[]{
                pad + y * cellW + cellW * 0.5,
                pad + x * cellH + cellH * 0.70
        };
    }

    /**
     * Provjerava da li su dva grada susjedi (gore/dolje/lijevo/desno).
     */
    private static boolean isNeighbor(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2) == 1;
    }

    /**
     * Pomjera liniju paralelno za dati offset (koristi se da se vide veze u oba smjera).
     *
     * @return niz {x1,y1,x2,y2} koordinate pomjerene linije
     */
    private static double[] offsetLine(double x1, double y1, double x2, double y2, double offset) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double len = Math.sqrt(dx * dx + dy * dy); //duzina linije
        if (len == 0) return new double[]{x1, y1, x2, y2};

        //normalni vektor
        double nx = -dy / len;
        double ny = dx / len;

        return new double[]{x1 + nx * offset, y1 + ny * offset, x2 + nx * offset, y2 + ny * offset};
    }

    /**
     * Skrati liniju na oba kraja za 'trim' piksela (da se ne preklapa sa krugovima stanica).
     *
     * @return niz {x1,y1,x2,y2} koordinate skraćene linije
     */
    private static double[] trimLine(double x1, double y1, double x2, double y2, double trim) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double len = Math.sqrt(dx * dx + dy * dy);
        if (len == 0) return new double[]{x1, y1, x2, y2};

        //jedinicni vektor
        double ux = dx / len;
        double uy = dy / len;

        return new double[]{
                x1 + ux * trim, y1 + uy * trim,
                x2 - ux * trim, y2 - uy * trim
        };
    }

    /**
     * Crta strelicu na kraju linije.
     */
    private static void drawArrow(GraphicsContext g, double x1, double y1, double x2, double y2) {
        double arrowLen = 6;
        double dx = x2 - x1;
        double dy = y2 - y1;
        double angle = Math.atan2(dy, dx);

        // zakrenemo strelice pod uglom od 30 stepeni
        double xA = x2 - arrowLen * Math.cos(angle - Math.PI / 6);
        double yA = y2 - arrowLen * Math.sin(angle - Math.PI / 6);

        double xB = x2 - arrowLen * Math.cos(angle + Math.PI / 6);
        double yB = y2 - arrowLen * Math.sin(angle + Math.PI / 6);

        g.strokeLine(x2, y2, xA, yA);
        g.strokeLine(x2, y2, xB, yB);
    }

    /**
     * Crta transfer između autobuske i željezničke stanice u istom gradu.
     */
    private static void drawTransfer(GraphicsContext g,
                                     double x1, double y1, double x2, double y2) {
        // crveni halo
        g.setStroke(Color.rgb(255, 0, 0, 0.40));
        g.setLineWidth(6);
        g.strokeLine(x1, y1, x2, y2);

        // crvena linija
        g.setStroke(Color.RED);
        g.setLineWidth(4);
        g.strokeLine(x1, y1, x2, y2);
    }
}
