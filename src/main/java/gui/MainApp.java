package gui;

import algorithm.RouteCriterium;
import algorithm.RouteFinder;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.stage.Popup;
import javafx.stage.Stage;
import model.Country;
import model.Route;
import java.nio.file.Path;
import gui.util.DurationFormatter;
import javafx.scene.input.ScrollEvent;

/**
 * Glavna JavaFX aplikacija CityTransport
 * <p>
 * Učitava transportne podatke iz JSON fajla, omogućava generisanje mape sa dimenzijama po izboru,
 * odabir polazišta i odredišta, prikaz optimalne putanje po nekom od kriterijuma (tabela + mapa),
 * prikaz top 5 ruta i kupovinu karte uz generisanje računa.
 */
public class MainApp extends Application {

    /**
     * Pokrece i postavlja cijeli GUI aplikacije.
     * U ovoj metodi se učitavaju podaci iz JSON fajla, postavlja tabela i mapa,
     * povezuju se button-i i dogadjaji i prikazuje se glavni prozor (Stage).
     *
     * @param stage glavni prozor JavaFX aplikacije
     */
    @Override
    public void start(Stage stage) {

        // Servisi
        TransportService transportService = new TransportService();
        RouteFinder finder = new RouteFinder();
        ReceiptService receiptService = new ReceiptService();

        // Ucitavanje JSON-a
        final Country[] country = new Country[1];
        try {
            country[0] = transportService.loadCountry(Path.of("transport_data.json"));
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Ne mogu učitati JSON: " + ex.getMessage()).showAndWait();
            return;
        }

        // Stats - na vrhu
        Label stats = new Label();
        refreshStats(stats, receiptService);

        // Odabir gardova, kriterijuma, dugme za pronalazak rute, top5 i kupovinu karte
        ComboBox<String> cbFrom = new ComboBox<>(
                FXCollections.observableArrayList(transportService.listCityNames(country[0]))
        );
        cbFrom.setPromptText("Polazište (grad)");

        ComboBox<String> cbTo = new ComboBox<>(
                FXCollections.observableArrayList(transportService.listCityNames(country[0]))
        );
        cbTo.setPromptText("Odredište (grad)");

        ComboBox<RouteCriterium> cbCrit = new ComboBox<>(
                FXCollections.observableArrayList(RouteCriterium.values())
        );
        cbCrit.setPromptText("Kriterijum");
        cbCrit.setValue(RouteCriterium.SHORTEST_TIME);

        Button btnFind = new Button("Pronađi rutu");

        Button btnTop5 = new Button("Prikaz dodatnih ruta (Top 5)");
        btnTop5.setDisable(true);

        Button btnBuy = new Button("Kupovina karte");
        btnBuy.setDisable(true);

        // Trenutno izabrana ruta
        final Route[] currentBest = new Route[1];
        final String[] currentFrom = new String[1];
        final String[] currentTo = new String[1];

        final String[] pickedFrom = new String[1];
        final String[] pickedTo = new String[1];

        // Dimenzije mape n x m
        int initialN = Math.min(50, Math.max(1, country[0].getN()));
        int initialM = Math.min(50, Math.max(1, country[0].getM()));
        Spinner<Integer> spN = new Spinner<>(1, 50, initialN);
        Spinner<Integer> spM = new Spinner<>(1, 50, initialM);
        spN.setEditable(true);
        spM.setEditable(true);

        Button btnGen = new Button("Generiši mapu");

        Label lblDims = new Label("Dimenzije mape:");
        lblDims.setStyle("-fx-font-weight: bold;");
        Label lblN = new Label("n");
        Label lblM = new Label("m");
        Label lblX = new Label("×");

        HBox genRow = new HBox(10, lblDims, lblN, spN, lblX, lblM, spM, btnGen);
        genRow.setAlignment(Pos.CENTER_LEFT);
        genRow.setPadding(new Insets(5, 10, 0, 10));

        HBox searchRow = new HBox(10,
                new Label("Od:"), cbFrom,
                new Label("Do:"), cbTo,
                new Label("Kriterijum:"), cbCrit,
                btnFind
        );
        searchRow.setAlignment(Pos.CENTER_LEFT);
        searchRow.setPadding(new Insets(5, 10, 10, 10));

        //Gornji VBox - stats, red za generisanje mape, red za odabir gradova i pronalazak putanje
        VBox topBox = new VBox(5, stats, genRow, searchRow);
        topBox.setPadding(new Insets(10, 10, 0, 10));
        topBox.setStyle("-fx-background-color: #C3B1E1;");


        // Tabela
        TableView<RouteRow> table = new TableView<>();

        TableColumn<RouteRow, String> columnPolazak = new TableColumn<>("Polazak");
        columnPolazak.setCellValueFactory(new PropertyValueFactory<>("polazak"));

        TableColumn<RouteRow, String> columnDolazak = new TableColumn<>("Dolazak");
        columnDolazak.setCellValueFactory(new PropertyValueFactory<>("dolazak"));

        TableColumn<RouteRow, String> columnTip = new TableColumn<>("Tip");
        columnTip.setCellValueFactory(new PropertyValueFactory<>("tip"));

        TableColumn<RouteRow, Integer> columnCijena = new TableColumn<>("Cijena");
        columnCijena.setCellValueFactory(new PropertyValueFactory<>("cijena"));

        table.getColumns().setAll(columnPolazak, columnDolazak, columnTip, columnCijena);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); //kolone ispunjavaju cijeli prostor tabele

        // Summary - na dnu
        Label lblSummary = new Label("Ukupno: -");

        //Donji HBox - ukupna cijena i vrijeme rute, dugme za top 5, dugme za kupovinu karte
        HBox bottomBar = new HBox(15, lblSummary, new Region(), btnTop5, btnBuy);
        HBox.setHgrow(bottomBar.getChildren().get(1), Priority.ALWAYS); //
        bottomBar.setPadding(new Insets(10));
        bottomBar.setStyle("-fx-background-color: #C3B1E1;");

        // MAPA
        Canvas mapCanvas = new Canvas(550, 550);
        MapDrawer renderer = new MapDrawer(mapCanvas);

        final double baseW = 550;
        final double baseH = 550;
        final double[] zoom = new double[]{1.0};
        final double MIN_ZOOM = 0.6;
        final double MAX_ZOOM = 6.0;
        final double ZOOM_STEP = 1.08;

        final boolean[] pendingRedraw = new boolean[]{false};

        // Mali info button
        Button info = new Button("i");
        info.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #cccccc;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 2 6;"
        );

        // Popup info
        Popup infoPopup = new Popup();
        infoPopup.setAutoHide(true);

        Circle bus = new Circle(7, Color.DODGERBLUE);
        Circle train = new Circle(7, Color.web("#C3B1E1"));

        Line routeLine = new Line(0, 0, 20, 0);
        routeLine.setStroke(Color.RED);
        routeLine.setStrokeWidth(3);

        Label l1 = new Label("Autobuska stanica");
        Label l2 = new Label("Željeznička stanica");
        Label l3 = new Label("Optimalna ruta");

        HBox h1 = new HBox(10, bus, l1);
        HBox h2 = new HBox(10, train, l2);
        HBox h3 = new HBox(10, routeLine, l3);
        h1.setAlignment(Pos.CENTER_LEFT);
        h2.setAlignment(Pos.CENTER_LEFT);
        h3.setAlignment(Pos.CENTER_LEFT);

        VBox legendBox = new VBox(8, h1, h2, h3);
        legendBox.setStyle(
                "-fx-background-color: white;" +
                        "-fx-padding: 10;" +
                        "-fx-border-color: #cccccc;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );
        infoPopup.getContent().add(legendBox);

        info.setOnAction(e -> {
            if (infoPopup.isShowing()) {
                infoPopup.hide();
            } else {
                Bounds b = info.localToScreen(info.getBoundsInLocal());
                infoPopup.show(info, b.getMinX() - 10, b.getMaxY() + 10);
            }
        });

        //Dugme za resetovanje velicine mape
        Button btnResetView = new Button("Reset");

        // Header iznad mape
        HBox mapHeader = new HBox(8, info, btnResetView);
        mapHeader.setAlignment(Pos.CENTER);
        mapHeader.setPadding(new Insets(5, 0, 2, 0));

        // ScrollPane za mapu (ScrollPane kako bi mogli skrolovati prilikom uvecanja mape)
        ScrollPane mapScroll = new ScrollPane(mapCanvas);
        mapScroll.setPannable(true); // mapa se moze 'dragovati'
        mapScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        mapScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        mapScroll.setStyle("-fx-background-color: transparent;");

        //Dugme za resetovanje velicine mape
        btnResetView.setOnAction(e -> {
            zoom[0] = 1.0;

            //resetovanje na pocetnu velicinu
            mapCanvas.setWidth(baseW);
            mapCanvas.setHeight(baseH);

            renderer.draw(country[0], pickedFrom[0], pickedTo[0], currentBest[0]);
        });


        // VBox za mapu
        VBox mapBox = new VBox(mapScroll);
        mapBox.setAlignment(Pos.TOP_CENTER);
        mapBox.setPadding(new Insets(0, 0, 8, 0));
        VBox.setVgrow(mapScroll, Priority.ALWAYS);

        //VBox za cijelu desnu stranu
        VBox rightPane = new VBox(0, mapHeader, mapBox);
        rightPane.setPadding(new Insets(6));
        rightPane.setAlignment(Pos.TOP_CENTER);
        VBox.setVgrow(mapBox, Priority.ALWAYS);

        // Automatsko skaliranje canvasa sa dostupnim prostorom
        rightPane.layoutBoundsProperty().addListener((observable, oldB, newB) -> {

            // ako je zoom razlicit od 1 ne skaliramo canvas
            if (Math.abs(zoom[0] - 1.0) > 1e-9) return;

            double w = Math.max(320, newB.getWidth()- rightPane.getPadding().getLeft()
                    - rightPane.getPadding().getRight() - 10);

            double h = Math.max(320, newB.getHeight() - mapHeader.getHeight()
                    - rightPane.getPadding().getTop() - rightPane.getPadding().getBottom() - 10);

            mapCanvas.setWidth(w);
            mapCanvas.setHeight(h);

            renderer.draw(country[0], pickedFrom[0], pickedTo[0], currentBest[0]);
        });

        // Inicijalni draw
        renderer.draw(country[0], null, null, null);

        // Biranje from/to klikom na mapu
        mapCanvas.setOnMouseClicked(e -> {
            String city = renderer.pickCity(e.getX(), e.getY()); // vrati G_x_y
            if (city == null) return;

            if (pickedFrom[0] == null) {
                pickedFrom[0] = city;
                pickedTo[0] = null;
            } else if (pickedTo[0] == null) {
                pickedTo[0] = city;
            } else {
                pickedFrom[0] = city;
                pickedTo[0] = null;
            }

            cbFrom.setValue(pickedFrom[0]);
            cbTo.setValue(pickedTo[0]);

            renderer.draw(country[0], pickedFrom[0], pickedTo[0], null);

            if (pickedFrom[0] != null && pickedTo[0] != null) {
                RouteCriterium criterium = cbCrit.getValue();

                findAndApplyRoute(country[0], pickedFrom[0], pickedTo[0], criterium, finder,
                        table, lblSummary, btnBuy, btnTop5,
                        renderer, currentBest, currentFrom, currentTo);
            }
            else {
                currentBest[0] = null;
                currentFrom[0] = null;
                currentTo[0] = null;

                table.getItems().clear();
                lblSummary.setText("Ukupno: -");
                btnBuy.setDisable(true);
                btnTop5.setDisable(true);
            }
        });

        //Zumiranje mape
        mapCanvas.addEventFilter(ScrollEvent.SCROLL, ev -> { //filter-da uhvati dogadjaj prije ostalih handlera
            if (!ev.isControlDown()) return; //bez ctrl nista

            double factor = (ev.getDeltaY() > 0) ? ZOOM_STEP : (1.0 / ZOOM_STEP); //smjer skrola
            double newZoom = zoom[0] * factor;

            if (newZoom < MIN_ZOOM) newZoom = MIN_ZOOM;
            if (newZoom > MAX_ZOOM) newZoom = MAX_ZOOM;

            zoom[0] = newZoom;

            mapCanvas.setWidth(baseW * zoom[0]);
            mapCanvas.setHeight(baseH * zoom[0]);

            if (!pendingRedraw[0]) {
                pendingRedraw[0] = true;
                javafx.application.Platform.runLater(() -> {
                    renderer.draw(country[0], pickedFrom[0], pickedTo[0], currentBest[0]);
                    pendingRedraw[0] = false;
                });
            }
            ev.consume(); //dogadjaj je obradjen, ne prosljedjuje se dalje
        });

        // Split - tabela lijevo + mapa desno
        SplitPane centerSplit = new SplitPane(table, rightPane);
        centerSplit.setDividerPositions(0.60);
        centerSplit.setMinHeight(0);

        // Dugme "Pronadji rutu"
        btnFind.setOnAction(e -> {
            String from = cbFrom.getValue();
            String to = cbTo.getValue();
            RouteCriterium criterium = cbCrit.getValue();

            if (from == null || to == null) {
                new Alert(Alert.AlertType.WARNING, "Izaberi polazište i odredište.").showAndWait();
                return;
            }

            pickedFrom[0] = from;
            pickedTo[0] = to;

            findAndApplyRoute(country[0], from, to, criterium, finder,
                    table, lblSummary, btnBuy, btnTop5,
                    renderer, currentBest, currentFrom, currentTo);
        });

        // Dugme za generisanje mape
        btnGen.setOnAction(e -> {
            int n = spN.getValue();
            int m = spM.getValue();

            try {
                generator.TransportDataGenerator.generateToFile(n, m, "transport_data.json");

                country[0] = transportService.loadCountry(Path.of("transport_data.json"));

                cbFrom.setItems(FXCollections.observableArrayList(transportService.listCityNames(country[0])));
                cbTo.setItems(FXCollections.observableArrayList(transportService.listCityNames(country[0])));
                cbFrom.setValue(null);
                cbTo.setValue(null);

                pickedFrom[0] = null;
                pickedTo[0] = null;

                resetRouteUI(table, lblSummary, btnBuy, btnTop5,
                        renderer, country[0],
                        null, null,
                        currentBest, currentFrom, currentTo,
                        "Ukupno: -");

                new Alert(Alert.AlertType.INFORMATION, "Generisana nova mapa: " + n + "×" + m).showAndWait();

            } catch (Exception ex) {
                ex.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Greška pri generisanju/učitavanju: " + ex.getMessage()).showAndWait();
            }
        });

        // Dugme za kupovinu karte
        btnBuy.setOnAction(e -> {
            if (currentBest[0] == null) {
                new Alert(Alert.AlertType.WARNING, "Prvo pronađi rutu.").showAndWait();
                return;
            }
            try {
                receiptService.saveReceipt(currentBest[0], currentFrom[0], currentTo[0]);
                refreshStats(stats, receiptService);
                new Alert(Alert.AlertType.INFORMATION,
                        "Uspješno ste kupili kartu.\nRačun je sačuvan u folderu 'racuni'.")
                        .showAndWait();

            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Nemoguće generisati račun: " + ex.getMessage()).showAndWait();
            }
        });

        // Dugme za Top 5
        btnTop5.setOnAction(e -> {
            String from = cbFrom.getValue();
            String to = cbTo.getValue();
            RouteCriterium criterium = cbCrit.getValue();

            if (from == null || to == null) {
                new Alert(Alert.AlertType.WARNING, "Izaberi polazište i odredište.").showAndWait();
                return;
            }
            if (from.equals(to)) {
                new Alert(Alert.AlertType.INFORMATION, "Top 5 nema smisla ako je isti grad.").showAndWait();
                return;
            }

            Top5Window.show(stage, country[0], from, to, criterium, finder, (Route r) -> {
                try {
                    receiptService.saveReceipt(r, from, to);
                    refreshStats(stats, receiptService);
                    new Alert(Alert.AlertType.INFORMATION, "Račun je generisan u folderu 'racuni'.").showAndWait();
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR, "Nemoguće generisati račun: " + ex.getMessage()).showAndWait();
                }
            });
        });

        // Glavni VBox
        VBox mainContainer = new VBox();
        mainContainer.getChildren().addAll(topBox, centerSplit, bottomBar);
        VBox.setVgrow(centerSplit, Priority.ALWAYS);

        Scene scene = new Scene(mainContainer, 1100, 650);

        stage.setTitle("CityTransport");
        stage.setScene(scene);
        stage.setMinWidth(1050);
        stage.setMinHeight(650);
        stage.show();
    }


    /**
     * Učitava statistiku prodaje karata(broj računa i ukupan prihod) i ažurira labelu.
     *
     * @param label labela u koju se upisuje statistika
     * @param receiptService servis koji čita račune iz foldera i računa statistiku
     */
    private static void refreshStats(Label label, ReceiptService receiptService) {
        ReceiptStats stats = receiptService.readStats();
        label.setText("Prodato karata: " + stats.soldCount + "   |   Ukupan prihod: " + stats.totalIncome);
    }


    /**
     * Resetuje prikaz rute: prazni tabelu, postavlja summary, onemogućuje button-e,
     * resetuje trenutno izabranu rutu i crta(redraw-uje) mapu bez rute.
     *
     * @param table tabela u kojoj se prikazuju segmenti rute
     * @param lblSummary labela za ukupno vrijeme/cijenu
     * @param btnBuy dugme za kupovinu karte (deaktivira se)
     * @param btnTop5 dugme za prikaz Top 5 ruta (deaktivira se)
     * @param renderer objekat koji crta mapu na Canvas-u
     * @param country trenutna mapa koja se crta
     * @param from polazni grad (može biti null)
     * @param to odredišni grad (može biti null)
     * @param currentBest referenca na trenutnu izabranu najbolju rutu (postavlja se na null)
     * @param currentFrom polazište trenutno najbolje rute (postavlja se na null)
     * @param currentTo odredište trenutno najbolje rute (postavlja se na null)
     * @param summaryText tekst koji se upisuje u summary labelu
     */
    private static void resetRouteUI(TableView<RouteRow> table,
                                     Label lblSummary,
                                     Button btnBuy, Button btnTop5,
                                     MapDrawer renderer,
                                     Country country,
                                     String from, String to,
                                     Route[] currentBest,
                                     String[] currentFrom, String[] currentTo,
                                     String summaryText) {

        table.getItems().clear();
        lblSummary.setText(summaryText);
        btnBuy.setDisable(true);
        btnTop5.setDisable(true);

        currentBest[0] = null;
        currentFrom[0] = null;
        currentTo[0] = null;

        renderer.draw(country, from, to, null);
    }

    /**
     * Pronalazi optimalnu rutu za zadate parametre.
     * Ako ruta postoji: iscrta se na mapi, popuni se tabela, ažurira summary i omoguće se
     * button-i za kupovinu i Top 5.
     * Ako ruta ne postoji: UI se resetuje i prikazuje se poruka korisniku.
     *
     * @param country trenutna mapa
     * @param from polazni grad
     * @param to odredišni grad
     * @param criterium kriterijum pretrage (vrijeme, cijena, broj presjedanja)
     * @param finder objekat za pronalazak ruta
     * @param table tabela u kojoj se prikazuju segmenti rute
     * @param lblSummary labela za ukupno vrijeme/cijenu
     * @param btnBuy dugme za kupovinu karte(aktivira se kad ruta postoji)
     * @param btnTop5 dugme za Top 5 (aktivira se kad ruta postoji)
     * @param renderer objekat koji crta mapu i rutu na Canvas-u
     * @param currentBest referenca na trenutnu izabranu najbolju rutu
     * @param currentFrom polazište trenutno najbolje rute (bitno za generisanje računa)
     * @param currentTo odredište trenutno najbolje rute (bitno za generisanje računa)
     */
    private static void findAndApplyRoute(Country country,
                                          String from, String to,
                                          RouteCriterium criterium,
                                          RouteFinder finder,
                                          TableView<RouteRow> table,
                                          Label lblSummary,
                                          Button btnBuy, Button btnTop5,
                                          MapDrawer renderer,
                                          Route[] currentBest,
                                          String[] currentFrom, String[] currentTo) {

        if (from == null || to == null) return;

        if (from.equals(to)) {
            resetRouteUI(table, lblSummary, btnBuy, btnTop5, renderer, country,
                    from, to, currentBest, currentFrom, currentTo,
                    "Ukupno: 0min, 0 novčanih jedinica.");
            return;
        }

        Route route = finder.findRoute(country, from, to, criterium);

        if (route == null || route.getSegments() == null || route.getSegments().isEmpty()) {
            resetRouteUI(table, lblSummary, btnBuy, btnTop5, renderer, country,
                    from, to, currentBest, currentFrom, currentTo,
                    "Ukupno: -");

            new Alert(Alert.AlertType.INFORMATION, "Nema rute između ova dva grada.").showAndWait();

            return;
        }

        currentBest[0] = route;
        currentFrom[0] = from;
        currentTo[0] = to;

        renderer.draw(country, from, to, route);

        table.setItems(FXCollections.observableArrayList(
                route.getSegments().stream().map(RouteRow::new).toList()
        ));

        lblSummary.setText(
                "Ukupno: " + DurationFormatter.formatDuration(route.getTotalMinutes()) +
                        ", " + route.getTotalPrice() + " novčanih jedinica."
        );

        btnBuy.setDisable(false);
        btnTop5.setDisable(false);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
