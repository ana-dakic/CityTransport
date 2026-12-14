package gui;

import algorithm.RouteCriterium;
import algorithm.RouteFinder;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Country;
import model.Route;

import java.util.List;
import java.util.function.Consumer;
/**
 * Pomoćna (utility) klasa koja prikazuje prozor sa "Top 5" ruta
 * <p>
 * Prozor sadrži tabelu ruta (vrijeme, cijena, broj presjedanja) i dugme "Kupi kartu"
 * za svaku rutu. Kupovina se prosljedjuje funkciji onBuy koja se prosljeđuje iz
 * glavne aplikacije.
 */
public class Top5Window {

    /**
     * Privatni konstruktor sprečava kreiranje objekata ove klase.
     */
    private Top5Window() {}

    /**
     * Prikazuje prozor sa Top 5 ruta između dva grada.
     *
     * Metoda pronalazi dodatne rute pomoću RouteFinder-a, prikazuje ih u tabeli
     * i omogućava kupovinu karte za izabranu rutu.
     *
     * @param owner glavni prozor aplikacije
     * @param country transportna mapa
     * @param fromCity polazni grad
     * @param toCity odredišni grad
     * @param crit kriterijum pretrage (vrijeme, cijena, broj presjedanja)
     * @param finder objekat za pronalazak ruta
     * @param onBuy funkcija koja se poziva kada korisnik kupi kartu
     */
    public static void show(Stage owner,
                            Country country,
                            String fromCity,
                            String toCity,
                            RouteCriterium crit,
                            RouteFinder finder,
                            Consumer<Route> onBuy) {

        List<Route> routes = finder.findTopRoutes(country, fromCity, toCity, crit, 5);

        if (routes == null || routes.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION, "Nema dodatnih ruta za prikaz.").showAndWait();
            return;
        }

        TableView<TopRouteRow> table = new TableView<>();

        TableColumn<TopRouteRow, String> columnVrijeme = new TableColumn<>("Vrijeme");
        columnVrijeme.setCellValueFactory(new PropertyValueFactory<>("vrijeme"));

        TableColumn<TopRouteRow, Integer> columnCijena = new TableColumn<>("Cijena");
        columnCijena.setCellValueFactory(new PropertyValueFactory<>("cijena"));

        TableColumn<TopRouteRow, Integer> columnPresj = new TableColumn<>("Presjedanja");
        columnPresj.setCellValueFactory(new PropertyValueFactory<>("presjedanja"));

        TableColumn<TopRouteRow, Void> columnBuy = new TableColumn<>("Kupovina");
        columnBuy.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("Kupi kartu");

            {
                btn.setOnAction(e -> {
                    TopRouteRow row = getTableView().getItems().get(getIndex()); //vraca red gdje se dugme nalazi
                    if (row != null && row.getRoute() != null) {
                        onBuy.accept(row.getRoute()); //pozovi funkciju koju je proslijedio main i proslijedi joj ovu rutu
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });

        table.getColumns().addAll(columnVrijeme, columnCijena, columnPresj, columnBuy);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); //“Rastegni kolone da popune cijelu širinu tabele.”

        table.setItems(FXCollections.observableArrayList( //pretvori rute u TopRouteRow, napravi ObservableList i ubaci u tabelu
                routes.stream().limit(5).map(TopRouteRow::new).toList()
        ));

        Label title = new Label("Top 5 ruta: " + fromCity + " → " + toCity + " (" + crit + ")");
        title.setPadding(new Insets(10)); //unutrasnji razmak, da tekst ne bude zalijepljen na ivicu

        Button close = new Button("Zatvori");
        close.setOnAction(e -> ((Stage) close.getScene().getWindow()).close()); //close.getScene() → nađe scenu u kojoj je dugme (jer dugme živi u sceni).getWindow() → nađe prozor (Stage) u kojem je ta scena.close() → zatvori taj prozor
        HBox bottom = new HBox(close);
        bottom.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setTop(title);
        root.setCenter(table);
        root.setBottom(bottom);
        BorderPane.setMargin(table, new Insets(10));

        Stage dialog = new Stage();
        dialog.initOwner(owner); //prozor pripada glavnom prozoru
        dialog.initModality(Modality.WINDOW_MODAL); //dok je ovaj prozor otvoren ne moze se klikati glavni
        dialog.setTitle("Top 5 ruta");
        dialog.setScene(new Scene(root, 720, 450));
        dialog.show();
    }
}
