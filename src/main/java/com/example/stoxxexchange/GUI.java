package com.example.stoxxexchange;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.util.Duration;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;

public class GUI extends Application
{
    String lastQuery = "";
    String[] suggestions = {""};
    boolean selectingItem = false;

    //init other classes
    Data data = new Data();
    News news = new News();

    //init JavaFX components
    CandleStickChart<String, Number> candleChart;
    ToolBar toolBar;
    ToolBar sideBar;
    ListView<String> newsTicker;

    @Override
    public void start(Stage stage) {
        //Chart setup
        ObservableList<String> list = FXCollections.observableArrayList("jan","feb","mar","apr","may","jun","jul","aug","sep","oct","nov","dec");
        stage.setTitle("StoxxExchange");
        //defining the axes
        final CategoryAxis xAxis = new CategoryAxis(list);
        xAxis.setLabel("Month");

        final NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Price");

        candleChart = new CandleStickChart<>(xAxis, yAxis);
        candleChart.setLegendVisible(false);
        candleChart.setTitle("Stock Portfolio");

        ComboBox<StockItem> chooseStock = new ComboBox<>(); // Add <StockItem> type
        chooseStock.setEditable(true);
        chooseStock.setMaxWidth(150);

        chooseStock.setConverter(new StringConverter<StockItem>() {
            @Override
            public String toString(StockItem item) {
                return item != null ? item.getSymbol() : "";
            }

            @Override
            public StockItem fromString(String string) {
                // Allow free text entry - just wrap it as a StockItem with empty name
                if (string == null || string.isEmpty()) return null;
                return new StockItem(string, string);
            }
        });

        chooseStock.setCellFactory(lv -> new ListCell<StockItem>() {
            @Override
            protected void updateItem(StockItem item, boolean empty) {
                super.updateItem(item, empty);
                setText(item == null || empty ? "" : item.getName());
            }
        });

        PauseTransition pause = new PauseTransition(Duration.seconds(1));

        pause.setOnFinished(event -> {
            String input = chooseStock.getEditor().getText();
            if (input.length() < 2) return;
            if (input.equalsIgnoreCase(lastQuery)) {
                System.out.println("[GUI-start] skip search for: " + input + " (matches last query)");
                return;
            }

            lastQuery = input;
            String[] rawResults = data.getSymbolName(input);

            // Convert array to StockItem objects
            List<StockItem> items = new ArrayList<>();
            for (int i = 0; i < rawResults.length - 1; i += 2) {
                items.add(new StockItem(rawResults[i], rawResults[i + 1]));
            }

            selectingItem = true;
            chooseStock.getItems().setAll(items);
            selectingItem = false;
            chooseStock.show();
        });

        // Add this listener to replace selected name with symbol
        chooseStock.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectingItem = true;
                lastQuery = newVal.getSymbol();
                selectingItem = false;
            }
        });

        chooseStock.getEditor().textProperty().addListener((obs, oldText, newText) -> {
            if (selectingItem) return;
            pause.playFromStart();
        });

        TextField startYear = new TextField();
        startYear.setPromptText("Start Year");
        startYear.setMaxWidth(75);

        TextField endYear = new TextField();
        endYear.setPromptText("End Year");
        endYear.setMaxWidth(75);

        Button addStock = new Button("Add Stock");
        addStock.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent actionEvent) {
                String symbol = chooseStock.getEditor().getText().toUpperCase();
                String start = startYear.getText();
                String end = endYear.getText();

                if (symbol.length()>5)
                {
                    System.out.println("[GUI-addStock] Invalid symbol: " + symbol + " (too long)");
                    return;
                }

                addData(data.getSymbolPrice(symbol, start, end), symbol);

                chooseStock.getEditor().clear();
                chooseStock.getItems().clear();
                startYear.clear();
                endYear.clear();

                newsTicker.getItems().clear();
                String[][] stockNews = news.getNews(symbol, start + "-01-01", end + "-12-31");
                if (stockNews != null)
                {
                    for (String[] singleNews : stockNews)
                    {
                        if (singleNews.length > 1)
                        {
                            newsTicker.getItems().add(singleNews[1]);

                        }
                    }
                }
            }
        });

        //Toolbar setup (Bottom)
        toolBar = new ToolBar(
            chooseStock,
            startYear,
            endYear,
            addStock
        );

        //Toolbar setup Side
        sideBar = new ToolBar();

        String[][] generalNews = news.getNews();


        ObservableList<String> items = FXCollections.observableArrayList();

        if (generalNews != null) {
            for (String[] singleNews : generalNews) {
                // Index 1 enthält die Headline (basierend auf Ihrem vorherigen Code)
                if (singleNews.length > 1) {
                    items.add(singleNews[1]);
                }
            }
        }
                /*generalNews[0][1],
                generalNews[1][1],
                generalNews[2][1],
                generalNews[3][1] */
        newsTicker = new ListView<>(items);
        newsTicker.setMaxHeight(200);

        VBox vbox = new VBox();
        vbox.getChildren().addAll(candleChart, newsTicker);
        VBox.setVgrow(candleChart, javafx.scene.layout.Priority.ALWAYS);

        sideBar.setOrientation(Orientation.VERTICAL);

        //Scene setup
        BorderPane root = new BorderPane();
        root.setCenter(vbox);
        HBox hbox = new HBox();
        ListView listView = new ListView();

        listView.getItems().addAll("Item 1", "Item 2", "Item 3");
        hbox.getChildren().addAll(sideBar);
        root.setBottom(toolBar);
        root.setLeft(hbox);

        Scene scene = new Scene(root, 800, 600);
        String css = getClass().getResource("/styles/CandleStickChartStyles.css").toExternalForm();
        scene.getStylesheets().add(css);
        stage.setScene(scene);
        stage.show();





        String[][] newsResults = news.getNews("AAPL", "2025-12-01", "2025-12-30");

        for (int i = 0; i < newsResults.length; i++) {
            System.out.println("Source: " + newsResults[i][0]);
            System.out.println("Headline: " + newsResults[i][1]);
            System.out.println();
        }
    }

    public void addData(String[][] data, String symbol)
    {
        String[] months = {"jan","feb","mar","apr","may","jun","jul","aug","sep","oct","nov","dec"};

        for(int i = 0; i <= data.length-1; i += 12)
        {
            String name = symbol + ": " + data[i][0].substring(0, 4);
            System.out.println("[GUI-addData] name: " + name);

            XYChart.Series<String,Number> series = new XYChart.Series<>();
            series.setName(name);
            for(int k = 0; k < 12 && (i + k) < data.length; k++)
            {
                series.getData().add(
                        new XYChart.Data<>(months[k], Double.parseDouble(data[i+k][1]), new CandleStickChart.CandleStickExtraValues<Number>(Double.parseDouble(data[i+k][2]), Double.parseDouble(data[i+k][3]), Double.parseDouble(data[i+k][4]), data[i+k][0], name))
                );
            }

            // Add series to chart
            if (candleChart.getData() == null) {
                candleChart.setData(FXCollections.observableArrayList(series));
            } else {
                candleChart.getData().add(series);
            }

            CheckBox cb = new CheckBox(name);
            cb.setSelected(true);

            Button deleteBtn = new Button("✕");
            deleteBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: red; -fx-cursor: hand;");

            HBox stock = new HBox(5, cb, deleteBtn);
            stock.setAlignment(Pos.CENTER_LEFT);

            // Hide/show listener
            cb.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
                if (series.getNode() != null) {
                    series.getNode().setVisible(isNowSelected);
                }
                for (XYChart.Data<String, Number> dataPoint : series.getData()) {
                    if (dataPoint.getNode() != null) {
                        dataPoint.getNode().setVisible(isNowSelected);
                    }
                }
            });

            // Delete button
            deleteBtn.setOnAction(e -> {
                candleChart.getData().remove(series);       // removes series + cleans up chart nodes
                sideBar.getItems().remove(stock);           // removes the HBox from toolbar
            });

            sideBar.getItems().add(stock);
        }
    }
}