package com.example.stoxxexchange;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.util.Duration;

import javax.swing.*;
import javax.tools.Tool;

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

        ComboBox chooseStock = new ComboBox();
        chooseStock.setEditable(true);
        chooseStock.setMaxWidth(150);

        PauseTransition pause = new PauseTransition(Duration.seconds(1));

        pause.setOnFinished(event -> {
            String input = chooseStock.getEditor().getText();
            if (input.length() < 2) return;
            if (input.equalsIgnoreCase(lastQuery)) {
                System.out.println("[GUI-start] skip search for: " + input + " (matches last query)");
                return;
            }
            for (String suggestion : suggestions) {
                if (input.equalsIgnoreCase(suggestion))
                {
                    System.out.println("[GUI-start] skip search for: " + input + " (matches suggestion)");
                    return;
                }
            }

            lastQuery = input;
            suggestions = data.getSymbolName(input);
            selectingItem = true; // suppress the listener during setAll
            chooseStock.getItems().setAll(suggestions);
            selectingItem = false;
            chooseStock.show();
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

                addData(data.getSymbolPrice(symbol, start, end));

                chooseStock.getEditor().clear();
                chooseStock.getItems().clear();
                startYear.clear();
                endYear.clear();
            }
        });

        //Toolbar setup (Bottom)
        toolBar = new ToolBar(
            chooseStock,
            startYear,
            endYear,
            addStock
        );

        CheckBox test = new CheckBox("Test");
        CheckBox test2 = new CheckBox("Test2");
        CheckBox test3 = new CheckBox("Test3");

        //Toolbar setup Side
        sideBar = new ToolBar(
                test,
                test2,
                test3
        );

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
        ListView<String> newsTicker = new ListView<>(items);
        newsTicker.setMaxHeight(200);

        VBox vbox = new VBox();
        vbox.getChildren().addAll(candleChart, newsTicker);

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
        stage.setScene(scene);
        stage.show();





        String[][] newsResults = news.getNews("AAPL", "2025-12-01", "2025-12-30");

        for (int i = 0; i < newsResults.length; i++) {
            System.out.println("Source: " + newsResults[i][0]);
            System.out.println("Headline: " + newsResults[i][1]);
            System.out.println();
        }
    }

    public void addData(String[][] data)
    {
        String[] months = {"jan","feb","mar","apr","may","jun","jul","aug","sep","oct","nov","dec"};

        for(int i = 0; i <= data.length-1; i += 12)
        {
            String name = data[i][0].substring(0, 4);
            System.out.println("[GUI-addData] name: " + name);

            XYChart.Series<String,Number> series = new XYChart.Series<>();
            series.setName(name);
            for(int k = 0; k < 12 && (i + k) < data.length; k++)
            {
                series.getData().add(
                        new XYChart.Data<>(months[k], Double.parseDouble(data[i+k][1]), new CandleStickChart.CandleStickExtraValues<Number>(Double.parseDouble(data[i+k][2]), Double.parseDouble(data[i+k][3]), Double.parseDouble(data[i+k][4]), data[i+k][0]))
                );
            }

            ObservableList<XYChart.Series<String, Number>> chartData = candleChart.getData();
            if (chartData == null) {
                chartData = FXCollections.observableArrayList(series);
                candleChart.setData(chartData);
            } else {
                candleChart.getData().add(series);
            }
        }
    }
}