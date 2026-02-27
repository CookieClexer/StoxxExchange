package com.example.stoxxexchange;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.ScrollPane;
import javafx.stage.Stage;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.util.Duration;
import javafx.util.StringConverter;

import javax.tools.Tool;
import java.awt.*;
import java.net.URI;
import java.time.Year;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GUI extends Application
{
    String lastQuery = "";
    boolean selectingItem = false;

    //init other classes
    Data data = new Data();
    News news = new News();

    // Maps symbol -> its RadioButton in newsToolBar
    Map<String, RadioButton> newsRadioButtons = new HashMap<>();

    //List of all deleteButtons for clear all functionality
    List<Button> deleteButtons = new ArrayList<>();

    //init JavaFX components
    CandleStickChart<String, Number> candleChart;
    ToolBar toolBar;
    ToolBar sideBar;
    ToolBar newsToolBar;
    ListView<Hyperlink> newsTicker;
    ToggleGroup newsToggleGroup;

    @Override
    public void start(Stage stage) {
        // ==================== STAGE SETUP ====================
        stage.setTitle("StoxxExchange");

        // Initialize the toggle group for news radio buttons
        newsToggleGroup = new ToggleGroup();

        // ==================== CHART SETUP ====================
        // Define month labels for X-axis
        ObservableList<String> list = FXCollections.observableArrayList(
            "jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec"
        );

        // Define the axes
        final CategoryAxis xAxis = new CategoryAxis(list);
        xAxis.setLabel("Month");
        final NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Price");

        // Create candlestick chart
        candleChart = new CandleStickChart<>(xAxis, yAxis);
        candleChart.setLegendVisible(false);
        candleChart.setTitle("Stock Portfolio");
        candleChart.setData(FXCollections.observableArrayList());

        // ==================== STOCK SELECTION COMBOBOX ====================
        // Create editable ComboBox for stock symbol selection
        ComboBox<StockItem> chooseStock = new ComboBox<>();
        chooseStock.setEditable(true);
        chooseStock.setMaxWidth(150);

        // Set converter to display symbol in the editor
        chooseStock.setConverter(new StringConverter<StockItem>() {
            @Override
            public String toString(StockItem item) {
                return item != null ? item.getSymbol() : "";
            }

            @Override
            public StockItem fromString(String string) {
                // Allow free text entry - wrap it as a StockItem
                if (string == null || string.isEmpty()) return null;
                return new StockItem(string, string);
            }
        });

        // Set cell factory to display full name in dropdown
        chooseStock.setCellFactory(lv -> new ListCell<StockItem>() {
            @Override
            protected void updateItem(StockItem item, boolean empty) {
                super.updateItem(item, empty);
                setText(item == null || empty ? "" : item.getName());
            }
        });

        // Create pause transition for search delay (debounce)
        PauseTransition pause = new PauseTransition(Duration.seconds(1));

        // Handle search after pause (autocomplete functionality)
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

        // Listener to update lastQuery when user selects an item
        chooseStock.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectingItem = true;
                lastQuery = newVal.getSymbol();
                selectingItem = false;
            }
        });

        // Listener to trigger search when user types
        chooseStock.getEditor().textProperty().addListener((obs, oldText, newText) -> {
            if (selectingItem) return;
            pause.playFromStart();
        });

        // ==================== YEAR INPUT FIELDS ====================
        // Create text fields for date range selection
        TextField startYear = new TextField();
        startYear.setPromptText("Start Year");
        startYear.setMaxWidth(75);

        TextField endYear = new TextField();
        endYear.setPromptText("End Year");
        endYear.setMaxWidth(75);

        // ==================== ADD STOCK BUTTON ====================
        // Create button to add selected stock to chart
        Button addStock = new Button("Add Stock");
        addStock.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent actionEvent) {
                // Get input values
                String symbol = chooseStock.getEditor().getText().toUpperCase();
                String start = startYear.getText();
                String end = endYear.getText();

                // Validate symbol length
                if (symbol.length() > 5) {
                    System.out.println("[GUI-addStock] Invalid symbol: " + symbol + " (too long)");
                    return;
                }

                // Apply defaults for partial year range input
                if (start.isEmpty()) start = "1900";
                if (end.isEmpty()) end = String.valueOf(Year.now().getValue());

                // Fetch and add stock data to chart
                addData(data.getSymbolPrice(symbol, start, end), symbol);

                // Clear input fields
                chooseStock.getEditor().clear();
                chooseStock.getItems().clear();
                startYear.clear();
                endYear.clear();


                // Only add a news RadioButton the first time this symbol is added
                if (!newsRadioButtons.containsKey(symbol)) {
                    RadioButton rb = new RadioButton(symbol);
                    rb.setToggleGroup(newsToggleGroup);


                    String[][] stockNews = news.getNews(symbol, start + "-01-01", end + "-12-31");

                    // News ticker listener - display headlines when selected
                    rb.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
                        if (isNowSelected) {
                            // Populate news ticker with headlines from this stock
                            ObservableList<Hyperlink> newsItems = FXCollections.observableArrayList();
                            if (stockNews != null) {
                                for (String[] newsItem : stockNews) {
                                    if (newsItem.length > 1) {
                                        Hyperlink link = new Hyperlink(newsItem[1]);
                                        String url = newsItem[3];
                                        link.setOnAction(e -> {
                                            if(Desktop.isDesktopSupported())
                                            {
                                                try {
                                                    Desktop.getDesktop().browse(new java.net.URI(url));
                                                } catch (Exception ex) {
                                                    System.out.println("[GUI-newsLink] Error opening URL: " + ex.getMessage());
                                                }
                                            }
                                        });
                                        newsItems.add(link); // Add headline
                                    }
                                }
                            }
                            newsTicker.setItems(newsItems);
                        }
                    });


                    newsRadioButtons.put(symbol, rb);
                    newsToolBar.getItems().add(rb);
                }

            }
        });

        // ==================== TOOLBAR SETUP (BOTTOM) ====================
        // Create bottom toolbar with input controls
        toolBar = new ToolBar(
            chooseStock,
            startYear,
            endYear,
            addStock
        );

        // ==================== SIDEBAR SETUP (LEFT) ====================
        // Create vertical sidebar for stock list/controls
        sideBar = new ToolBar();
        sideBar.setOrientation(Orientation.VERTICAL);

        Button clearAll = new Button("Clear All");
        clearAll.setStyle("-fx-background-color: transparent; -fx-text-fill: red; -fx-cursor: hand;");
        clearAll.setOnAction(e -> {
            for (int i = 0; i < deleteButtons.size(); i++) {
                deleteButtons.get(i).fire(); // Trigger all delete buttons to clear chart and sidebar
                }
            });

        sideBar.getItems().add(clearAll);

        // ==================== NEWS TICKER SETUP ====================
        // Fetch general news
        String[][] generalNews = news.getNews();

        // Populate news items
        ObservableList<Hyperlink> items = FXCollections.observableArrayList();
        if (generalNews != null) {
            for (String[] singleNews : generalNews) {
                if (singleNews.length > 1) {
                    Hyperlink link = new Hyperlink(singleNews[1]);
                    String url = singleNews[3];
                    link.setOnAction(e -> {
                        if(Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE))
                        {
                            new Thread(() -> {
                                try {
                                    Desktop.getDesktop().browse(new URI(url));
                                } catch (Exception ex) {
                                    System.out.println("[GUI-newsLink] Error opening URL: " + ex.getMessage());
                                }
                            });
                        }
                    });
                    items.add(link);
                }
            }
        }

        // Create news ticker ListView
        newsTicker = new ListView<>(items);
        newsTicker.setPrefHeight(200);
        newsTicker.setMinWidth(1000);


        newsToolBar = new ToolBar(new Label("Enable / Disable News:"));
        newsToolBar.setOrientation(Orientation.VERTICAL);
        newsToolBar.setMaxWidth(150);
        newsToolBar.setMinWidth(150);

        if (!newsRadioButtons.containsKey("general"))
        {
            RadioButton generalNewsRb = new RadioButton("General-News");
            generalNewsRb.setToggleGroup(newsToggleGroup);
            generalNewsRb.setSelected(true);

            String[][] genNews = news.getNews();
            Tooltip genNewsTooltip = new Tooltip(); // Assuming summary is at index 2

            generalNewsRb.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {;
                if (isNowSelected) {
                    ObservableList<Hyperlink> generalNewsItems = FXCollections.observableArrayList();
                    if (genNews != null) {
                        for (String[] newsItem : genNews) {
                            if (newsItem.length > 1) {
                                Hyperlink link = new Hyperlink(newsItem[1]);
                                String url = newsItem[3];
                                link.setOnAction(e -> {
                                    if(Desktop.isDesktopSupported())
                                    {
                                        try {
                                            Desktop.getDesktop().browse(new java.net.URI(url));
                                        } catch (Exception ex) {
                                            System.out.println("[GUI-newsLink] Error opening URL: " + ex.getMessage());
                                        }
                                    }
                                });
                                generalNewsItems.add(link); // Add headline
                            }
                        }
                    }
                    newsTicker.setItems(generalNewsItems);
                }
            });

            newsToolBar.getItems().add(generalNewsRb);
        }

        // ==================== LAYOUT SETUP ====================
        //Create horizontal Box for news ticker and news selector
        ScrollPane newsToolBarScroll = new ScrollPane(newsToolBar);
        newsToolBarScroll.setFitToHeight(true);
        newsToolBarScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        newsToolBarScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        newsToolBarScroll.setMaxWidth(150);
        newsToolBarScroll.setMinWidth(150);

        HBox newsBox = new HBox();
        newsBox.getChildren().addAll(newsToolBarScroll, newsTicker);
        HBox.setHgrow(newsTicker, javafx.scene.layout.Priority.ALWAYS);

        // Create vertical box for chart and news ticker
        VBox vbox = new VBox();
        vbox.getChildren().addAll(candleChart, newsBox);
        VBox.setVgrow(candleChart, javafx.scene.layout.Priority.ALWAYS);

        //Create vBox for sideBar and info-Label
        ScrollPane sideBarScroll = new ScrollPane(sideBar);
        sideBarScroll.setFitToWidth(true);
        sideBarScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        sideBarScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        VBox sideInfo = new VBox();
        sideInfo.getChildren().addAll(new Label("Select Stocks to \ndisplay on Chart:"), sideBarScroll);
        sideInfo.setMinWidth(150);
        sideInfo.setMaxWidth(150);
        VBox.setVgrow(sideBarScroll, javafx.scene.layout.Priority.ALWAYS);

        // Create horizontal box for sidebar
        HBox hbox = new HBox();
        hbox.getChildren().addAll(sideInfo);

        // Create main layout with BorderPane
        BorderPane root = new BorderPane();
        root.setCenter(vbox);
        root.setLeft(hbox);
        root.setBottom(toolBar);

        // ==================== SCENE SETUP ====================
        // Create and configure scene
        Scene scene = new Scene(root, 800, 600);
        String css = getClass().getResource("/styles/CandleStickChartStyles.css").toExternalForm();
        scene.getStylesheets().add(css);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    public void addData(String[][] data, String symbol)
    {
        if (data == null || data.length == 0) return;

        String[] months = {"jan","feb","mar","apr","may","jun","jul","aug","sep","oct","nov","dec"};

        // Collect existing series names once for O(1) duplicate checks inside the loop
        java.util.Set<String> existingNames = new java.util.HashSet<>();
        for (XYChart.Series<String, Number> s : candleChart.getData()) {
            existingNames.add(s.getName());
        }

        for(int i = 0; i <= data.length-1; i += 12)
        {
            String name = symbol + ": " + data[i][0].substring(0, 4);
            System.out.println("[GUI-addData] name: " + name);

            // Skip years that are already loaded in the chart
            if (existingNames.contains(name)) {
                System.out.println("[GUI-addData] skipping duplicate: " + name);
                continue;
            }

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

            // Remove/re-add series so the chart axes resize correctly
            cb.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
                if (isNowSelected) {
                    if (!candleChart.getData().contains(series)) {
                        candleChart.getData().add(series);
                    }
                } else {
                    candleChart.getData().remove(series);
                }
            });

            // Delete button
            deleteBtn.setOnAction(e -> {
                candleChart.getData().remove(series);       // removes series + cleans up chart nodes
                sideBar.getItems().remove(stock);           // removes the HBox from toolbar

                // If no sidebar items remain for this symbol, remove its news RadioButton
                boolean hasRemaining = sideBar.getItems().stream().anyMatch(item -> {
                    if (item instanceof HBox) {
                        return ((HBox) item).getChildren().stream().anyMatch(node ->
                            node instanceof CheckBox &&
                            ((CheckBox) node).getText().startsWith(symbol + ": ")
                        );
                    }
                    return false;
                });
                if (!hasRemaining && newsRadioButtons.containsKey(symbol)) {
                    newsToolBar.getItems().remove(newsRadioButtons.get(symbol));
                    newsRadioButtons.remove(symbol);
                }
            });

            deleteButtons.add(deleteBtn);

            sideBar.getItems().add(stock);
        }
    }
}
