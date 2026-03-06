package com.example.stoxxexchange;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.util.StringConverter;

import java.time.Year;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
 * StoxxExchange
 * Klasse: GUI
 * Entwickelt von: Kenny (Primär) und Jakob (Sekundär)
 * Beschreibung: Diese Klasse implementiert die grafische Benutzeroberfläche der StoxxExchange-Anwendung.
 * Sie ermöglicht es den Benutzern, Aktien zu suchen, deren Kursdaten in einem Kerzenchart anzuzeigen und relevante Nachrichten zu den Aktien zu lesen.
 * Die GUI ist in JavaFX implementiert und nutzt die StockExchangeService-Klasse, um Daten und Nachrichten von externen APIs abzurufen.
 * Benutzer können Aktien hinzufügen und entfernen, sowie zwischen allgemeinen Nachrichten und aktienspezifischen Nachrichten wechseln.
 */

public class GUI extends Application {
    //Definierung von globalen Variablen
    private String lastQuery = "";
    private boolean selectingItem = false;

    // Service Layer - zentrale Business-Logik
    private final StockExchangeService stockExchangeService;

    // UI Elemente, die von mehreren Methoden benötigt werden
    private final Map<String, RadioButton> newsRadioButtons = new HashMap<>();
    private final List<Button> deleteButtons = new ArrayList<>();

    private CandleStickChart<String, Number> candleChart;
    private ToolBar sideBar;
    private ToolBar newsToolBar;
    private ListView<Hyperlink> newsTicker;
    private ToggleGroup newsToggleGroup;

    private final Stage browserStage = new Stage();

    public GUI() {
        // Initialisierung der Service-Schicht mit ihren Abhängigkeiten
        Data data = new Data();
        News news = new News();
        Browser browser = new Browser(browserStage);

        this.stockExchangeService = new StockExchangeService(data, news, browser);
    }

    //Start Methode, die die gesamte GUI aufbaut und anzeigt
    @Override
    public void start(Stage stage) {
        newsToggleGroup = new ToggleGroup();

        //List der Monatsnamen für die X-Achse des Kerzencharts
        ObservableList<String> monthLabels = FXCollections.observableArrayList(
            "jan", "feb", "mar", "apr", "may", "jun",
            "jul", "aug", "sep", "oct", "nov", "dec"
        );

        //Achsen für das Kerzenchart erstellen
        final CategoryAxis xAxis = new CategoryAxis(monthLabels);
        xAxis.setLabel("Month");
        final NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Price");

        // Kerzenchart erstellen und konfigurieren
        candleChart = new CandleStickChart<>(xAxis, yAxis);
        candleChart.setLegendVisible(false);
        candleChart.setTitle("StoxxExchange - Everything starts with analysis");
        candleChart.setData(FXCollections.observableArrayList());

        //Textfeld mit Dropdown für die Aktiensuche erstellen
        ComboBox<StockItem> chooseStock = new ComboBox<>();
        chooseStock.setEditable(true);
        chooseStock.setMaxWidth(200);

        // Textfeld zeigt das Kürzel, Dropdown zeigt den vollständigen Firmennamen
        chooseStock.setConverter(new StringConverter<>() {
            @Override
            public String toString(StockItem item) {
                return item != null ? item.getSymbol() : "";
            }

            @Override
            public StockItem fromString(String string) {
                if (string == null || string.isEmpty()) return null;
                return new StockItem(string, string);
            }
        });

        chooseStock.setCellFactory(_ -> new ListCell<>() {
            @Override
            protected void updateItem(StockItem item, boolean empty) {
                super.updateItem(item, empty);
                setText(item == null || empty ? "" : item.getName());
            }
        });

        // Suche erst 1 Sekunde nach dem letzten Tastendruck auslösen
        PauseTransition pause = new PauseTransition(Duration.seconds(1));
        pause.setOnFinished(_ -> {
            String input = chooseStock.getEditor().getText();
            if (input.length() < 2) return;
            if (input.equalsIgnoreCase(lastQuery)) return;

            lastQuery = input;
            String[] rawResults = stockExchangeService.searchStockSymbols(input);

            // Rückgabe besteht immer aus Symbolen und Namen im Wechsel, also 2 Einträge pro Ergebnis
            // Diese müssen in StockItem-Objekte umgewandelt werden, damit ComboBox sie korrekt anzeigen kann
            List<StockItem> items = new ArrayList<>();
            for (int i = 0; i < rawResults.length - 1; i += 2) {
                items.add(new StockItem(rawResults[i], rawResults[i + 1]));
            }

            // Verhindern, dass die Auswahl-Listener ausgelöst werden, während die Liste aktualisiert wird
            selectingItem = true;
            chooseStock.getItems().setAll(items);
            selectingItem = false;
            chooseStock.show();
        });

        // Listener, um die Auswahl eines Dropdown-Items zu erkennen und das Kürzel zu speichern
        chooseStock.getSelectionModel().selectedItemProperty().addListener((_, _, newVal) -> {
            if (newVal != null) {
                selectingItem = true;
                lastQuery = newVal.getSymbol();
                selectingItem = false;
            }
        });

        // Listener, um den Timer zurückzusetzen, wenn der Benutzer weiter tippt, damit die Suche erst 1 Sekunde nach dem letzten Tastendruck erfolgt
        chooseStock.getEditor().textProperty().addListener((_, _, _) -> {
            if (!selectingItem) pause.playFromStart();
        });

        // Zwei Textfelder für die Eingabe der Jahre erstellen, mit Platzhaltertext und fester Breite
        TextField startYear = new TextField();
        startYear.setPromptText("Start Year");
        startYear.setMaxWidth(100);

        TextField endYear = new TextField();
        endYear.setPromptText("End Year");
        endYear.setMaxWidth(100);


        // Button zum Hinzufügen der Aktie zum Chart erstellen
        Button addStock = new Button("Add Stock");
        addStock.setOnAction(_ -> {
            String symbol = chooseStock.getEditor().getText().toUpperCase();
            // Standardwerte verwenden, wenn kein Jahr eingegeben wurde
            String start = startYear.getText().isEmpty() ? "1900" : startYear.getText();
            // Year.now().getValue() gibt das aktuelle Jahr zurück, damit immer bis zum aktuellen Jahr angezeigt wird, wenn kein Endjahr eingegeben wurde
            String end   = endYear.getText().isEmpty()   ? String.valueOf(Year.now().getValue()) : endYear.getText();

            // Einfache Validierung der Eingaben: Symbol darf nicht leer sein und muss maximal 5 Zeichen lang sein (z.B. "AAPL", "GOOGL", "MSFT")
            if (symbol.length() > 5) return;

            addData(stockExchangeService.getStockPriceData(symbol, start, end), symbol);

            // Eingabefelder zurücksetzen, damit der Benutzer sofort eine weitere Aktie eingeben kann
            chooseStock.getEditor().clear();
            chooseStock.getItems().clear();
            startYear.clear();
            endYear.clear();

            // wenn bereits ein RadioButton für dieses Symbol existiert, muss kein neuer erstellt werden, da die News dann sowieso schon aktiviert sind
            if (!newsRadioButtons.containsKey(symbol)) {
                RadioButton rb = new RadioButton(symbol);
                rb.setToggleGroup(newsToggleGroup);

                String[][] stockNews = stockExchangeService.getStockNews(symbol, start + "-01-01", end + "-12-31");

                rb.selectedProperty().addListener((_, _, isNowSelected) -> {
                    if (isNowSelected) newsTicker.setItems(buildNewsLinks(stockNews));
                });

                newsRadioButtons.put(symbol, rb);
                newsToolBar.getItems().add(rb);
            }
        });

        // ToolBar für die Eingabe der Aktie und der Jahre erstellen
        ToolBar toolBar = new ToolBar(chooseStock, startYear, endYear, addStock);

        // Vertikale ToolBar auf der linken Seite für die Liste der hinzugefügten Aktien und deren Lösch-Buttons erstellen
        sideBar = new ToolBar();
        sideBar.setOrientation(Orientation.VERTICAL);

        // Button zum Entfernen aller Aktien auf einmal erstellen, indem alle individuellen Lösch-Buttons gefeuert werden
        Button clearAll = new Button("Clear All");
        clearAll.setStyle("-fx-background-color: transparent; -fx-text-fill: #992626; -fx-cursor: hand;");
        clearAll.setOnAction(_ -> new ArrayList<>(deleteButtons).forEach(Button::fire));
        sideBar.getItems().add(clearAll);

        // News-Ticker auf der rechten Seite erstellen, der die Schlagzeilen als anklickbare Hyperlinks anzeigt
        String[][] generalNews = stockExchangeService.getGeneralNews();

        newsTicker = new ListView<>(buildNewsLinks(generalNews));
        newsTicker.setPrefHeight(200);
        newsTicker.setMinWidth(1000);

        newsToolBar = new ToolBar(new Label("Enable / Disable News:"));
        newsToolBar.setOrientation(Orientation.VERTICAL);
        newsToolBar.setMaxWidth(150);
        newsToolBar.setMinWidth(150);

        // Standardmäßig werden die allgemeinen Nachrichten angezeigt, daher wird dafür ein RadioButton erstellt und ausgewählt
        RadioButton generalNewsRb = new RadioButton("General-News");
        generalNewsRb.setToggleGroup(newsToggleGroup);
        generalNewsRb.setSelected(true);
        generalNewsRb.selectedProperty().addListener((_, _, isNowSelected) -> {
            if (isNowSelected) newsTicker.setItems(buildNewsLinks(generalNews));
        });
        newsToolBar.getItems().add(generalNewsRb);

        // ScrollPane für die News-ToolBar erstellen, damit sie bei vielen Aktien nicht unendlich lang wird
        ScrollPane newsToolBarScroll = new ScrollPane(newsToolBar);
        newsToolBarScroll.setFitToHeight(true);
        newsToolBarScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        newsToolBarScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        newsToolBarScroll.setMaxWidth(150);
        newsToolBarScroll.setMinWidth(150);

        // HBox erstellen, um die News-ToolBar und den News-Ticker nebeneinander anzuordnen.
        HBox newsBox = new HBox(newsToolBarScroll, newsTicker);
        HBox.setHgrow(newsTicker, Priority.ALWAYS);

        // VBox erstellen, um das Kerzenchart und die News-Box übereinander anzuordnen.
        VBox centerBox = new VBox(candleChart, newsBox);
        VBox.setVgrow(candleChart, Priority.ALWAYS);

        // ScrollPane für die Seitenleiste erstellen, damit sie bei vielen Aktien nicht unendlich lang wird.
        ScrollPane sideBarScroll = new ScrollPane(sideBar);
        sideBarScroll.setFitToWidth(true);
        sideBarScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        sideBarScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        VBox sideInfo = new VBox(new Label("Select Stocks to \ndisplay on Chart:"), sideBarScroll);
        sideInfo.setMinWidth(150);
        sideInfo.setMaxWidth(150);
        VBox.setVgrow(sideBarScroll, Priority.ALWAYS);

        BorderPane root = new BorderPane();
        root.setCenter(centerBox);
        root.setLeft(sideInfo);
        root.setBottom(toolBar);

        // CSS-Stylesheet laden und anwenden, um das Aussehen der Anwendung zu verbessern
        Scene scene = new Scene(root, 800, 600);
        var cssUrl = getClass().getResource("/styles/CandleStickChartStyles.css");
        if (cssUrl != null) scene.getStylesheets().add(cssUrl.toExternalForm());

        //Stage einstellen und anzeigen
        stage.setTitle("StoxxExchange");
        stage.getIcons().add(new Image("icon.png"));
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    // Newsitems in anklickbare Hyperlinks umwandeln, die die zugehörigen URLs im Browser öffnen, wenn sie angeklickt werden
    private ObservableList<Hyperlink> buildNewsLinks(String[][] newsData) {
        ObservableList<Hyperlink> links = FXCollections.observableArrayList();
        if (newsData == null) return links;
        for (String[] item : newsData) {
            if (item.length > 3) {
                Hyperlink link = new Hyperlink(item[1]);
                String url = item[3];
                link.setOnAction(_ -> stockExchangeService.openUrlInBrowser(url));
                links.add(link);
            }
        }
        return links;
    }

    // Funktion um Daten zum Kerzenchart hinzuzufügen.
    public void addData(String[][] data, String symbol) {
        // Wenn keine Daten zurückgegeben wurden, muss auch nichts hinzugefügt werden
        if (data == null || data.length == 0) return;

        // Monatsnamen für die X-Achse, damit nicht einfach nur "1", "2", "3" etc. angezeigt wird, sondern die tatsächlichen Monatsnamen
        String[] months = {"jan","feb","mar","apr","may","jun","jul","aug","sep","oct","nov","dec"};

        // Bestehende Serien-Namen sammeln, um Duplikate effizient zu überspringen
        Set<String> existingNames = new HashSet<>();
        for (XYChart.Series<String, Number> s : candleChart.getData()) {
            existingNames.add(s.getName());
        }

        // Daten sind monatsweise sortiert – je 12 Einträge ergeben ein Kalenderjahr
        for (int i = 0; i < data.length; i += 12) {
            String name = symbol + ": " + data[i][0].substring(0, 4);

            // Wenn bereits eine Serie mit diesem Namen existiert, wird sie übersprungen.
            if (existingNames.contains(name)) continue;

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(name);
            for (int k = 0; k < 12 && (i + k) < data.length; k++) {
                series.getData().add(new XYChart.Data<>(
                    months[k],
                    Double.parseDouble(data[i + k][1]),
                    // Open, High, Low, Close und Datum als ExtraValues speichern, damit sie im Tooltip angezeigt werden können
                    new CandleStickChart.CandleStickExtraValues<Number>(
                        Double.parseDouble(data[i + k][2]),
                        Double.parseDouble(data[i + k][3]),
                        Double.parseDouble(data[i + k][4]),
                        data[i + k][0],
                        name
                    )
                ));
            }

            // erstellte Serie zum Chart hinzufügen, damit sie sofort sichtbar ist
            candleChart.getData().add(series);

            // CheckBox und Lösch-Button für die neue Serie erstellen und in die Seitenleiste einfügen
            CheckBox cb = new CheckBox(name);
            cb.setSelected(true);
            cb.selectedProperty().addListener((_, _, isNowSelected) -> {
                if (isNowSelected) {
                    if (!candleChart.getData().contains(series)) candleChart.getData().add(series);
                } else {
                    candleChart.getData().remove(series);
                }
            });

            Button deleteBtn = new Button("✕");
            deleteBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #992626; -fx-cursor: hand;");

            // HBox erstellen, um die CheckBox und den Lösch-Button nebeneinander anzuordnen, und sie dann in die Seitenleiste einfügen
            HBox stock = new HBox(5, cb, deleteBtn);
            stock.setAlignment(Pos.CENTER_LEFT);

            // wenn der Lösch-Button geklickt wird, wird die zugehörige Serie aus dem Chart entfernt, der Eintrag aus der Seitenleiste gelöscht
            // und der Lösch-Button selbst aus der Liste der Lösch-Buttons entfernt, damit er nicht mehr von "Clear All" gefeuert wird
            deleteBtn.setOnAction(_ -> {
                candleChart.getData().remove(series);
                sideBar.getItems().remove(stock);
                deleteButtons.remove(deleteBtn);

                // News-RadioButton erst entfernen, wenn kein Jahr dieses Symbols mehr übrig ist
                boolean hasRemaining = sideBar.getItems().stream()
                    .filter(item -> item instanceof HBox)
                    .flatMap(item -> ((HBox) item).getChildren().stream())
                    .anyMatch(node -> node instanceof CheckBox &&
                              ((CheckBox) node).getText().startsWith(symbol + ": "));

                if (!hasRemaining && newsRadioButtons.containsKey(symbol)) {
                    newsToolBar.getItems().remove(newsRadioButtons.remove(symbol));
                }
            });

            deleteButtons.add(deleteBtn);
            sideBar.getItems().add(stock);
        }
    }
}
