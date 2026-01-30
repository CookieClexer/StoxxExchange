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

        int[] data1 = {23,14,15,24,34,36,22,45,43,17,29,25,
                       30,32,68,23,45,49,39,28,34,40,38,29,
                       66, 67, 10};
        int[] data2 = {33,34,25,44,39,16,55,54,48,27,37,29};
        addData(data1, "Portfolio A", 2024, 2);
        addData(data2, "Portfolio B", 2025, 6);

        System.out.printf(LineChart.getClassCssMetaData().toString());
    }

    public void addData(int[] data, String name, int year, int startMonth)
    {
        String[] months = {"jan","feb","mar","apr","may","jun","jul","aug","sep","oct","nov","dec"};
        XYChart.Series<String,Number> series;

        int length = data.length;

        // Convert to 0-based month index for arrays
        startMonth --;

        int index = 0;
        int k = 0; // year
        int monthStart;

        while (index < length) {
            series = new XYChart.Series<>();
            int currentYear = year + k;
            series.setName(name + ": " + currentYear);

            if (k == 0)
            {
                monthStart = startMonth;
            }
            else
            {
                monthStart = 0;
            }

            int monthsInYear = Math.min(12 - monthStart, length - index); // Calculate how many months to add for this year

            System.out.printf("year %d monthStart: %d months to add: %d\n", currentYear, monthStart, monthsInYear);

            for (int m = 0; m < monthsInYear; m++) {
                int monthIndex = monthStart + m;
                int value = data[index];
                series.getData().add(new XYChart.Data<>(months[monthIndex], value));
                System.out.printf("Adding data: %s %d (dataIndex=%d)\n", months[monthIndex], value, index);
                index++;
            }

            if (!series.getData().isEmpty()) {
                lineChart.getData().add(series);
                System.out.printf("Added series for year %d\n", currentYear);
            }

            k++;
        }
    }
}
