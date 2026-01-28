package com.example.stoxxexchange;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.stage.Stage;

public class GUI extends Application
{
    LineChart<String,Number> lineChart;
    @Override
    public void start(Stage stage) {
        ObservableList<String> list = FXCollections.observableArrayList("jan","feb","mar","apr","may","jun","jul","aug","sep","oct","nov","dec");
        stage.setTitle("StoxxExchange");
        //defining the axes
        final CategoryAxis xAxis = new CategoryAxis(list);
        final NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Month");

        //creating the chart
        lineChart = new LineChart<String,Number>(xAxis,yAxis);
        lineChart.setTitle("Stock Portfolio");

        Scene scene  = new Scene(lineChart,800,600);
        stage.setScene(scene);
        stage.show();

        int[] data1 = {23,14,15,24,34,36,22,45,43,17,29,25,30,32,68,23,45,49,39,28,34,40,38,29,33};
        int[] data2 = {33,34,25,44,39,16,55,54,48,27,37,29};
        addData(data1, "Portfolio A", 2024);
        addData(data2, "Portfolio B", 2025);

        Data data = new Data();

        data.getSymbolName("APPLE");
    }

    public void addData(int[] data, String name, int year) {
        String[] months = {"jan","feb","mar","apr","may","jun","jul","aug","sep","oct","nov","dec"};
        XYChart.Series<String,Number> series;

        int length = data.length;
        int totalyears = length / 12 + 1;
        for (int k = 0; k < totalyears; k++) {
            series = new XYChart.Series<>();
            int currentYear = year + k;
            series.setName(name + ": " + currentYear);
            int yearLength = Math.min((data.length - (12 * k)), 12);

            System.out.printf("year length: %d\n", yearLength);

            for (int i = 0; i < yearLength; i++) {
                series.getData().add(new XYChart.Data<>(months[i], data[i + (12 * k)]));
            }

            if(yearLength > 0)
            {
                lineChart.getData().add(series);
            }
        }

    }
}
