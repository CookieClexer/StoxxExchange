package com.example.stoxxexchange;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.stage.Stage;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.StackPane;


public class GUI extends Application
{
    Data data = new Data();

    LineChart<String,Number> lineChart;
    @Override
    public void start(Stage stage) {
        ObservableList<String> list = FXCollections.observableArrayList("jan","feb","mar","apr","may","jun","jul","aug","sep","oct","nov","dec");
        stage.setTitle("StoxxExchange");
        //defining the axes
        final CategoryAxis xAxis = new CategoryAxis(list);
        xAxis.setLabel("Month");

        final NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Price");

        //creating the chart
        final CandleStickChart<String, Number> candleChart = new CandleStickChart<>(xAxis, yAxis);
        candleChart.setLegendVisible(false);
        candleChart.setTitle("Stock Portfolio");

        StackPane root = new StackPane();
        root.getChildren().add(candleChart);

        Scene scene  = new Scene(root, 800, 600);
        stage.setScene(scene);
        stage.show();

        data.getSymbolName("APPLE");
        addData(data.getSymbolPrice("AAPL", "2020", "2025"), candleChart);

        News news = new News();

        String[][] newsData = news.getNews();
    }

    public void addData(String[][] data, CandleStickChart<String, Number> candleChart)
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
                        new XYChart.Data<>(months[k], Double.parseDouble(data[i+k][1]), new CandleStickChart.CandleStickExtraValues<Number>(Double.parseDouble(data[i+k][2]), Double.parseDouble(data[i+k][3]), Double.parseDouble(data[i+k][4])))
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