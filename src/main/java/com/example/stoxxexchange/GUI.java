package com.example.stoxxexchange;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.application.Platform;
import javafx.scene.Node;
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
        lineChart = new LineChart<>(xAxis,yAxis);
        lineChart.setTitle("Stock Portfolio");
        // Enable drawing of symbols so individual data nodes are visible
        lineChart.setCreateSymbols(true);

        Scene scene  = new Scene(lineChart,800,600);
        stage.setScene(scene);
        stage.show();

        int[] data1 = {60, 55, 65, 75, 60, 70, 85, 90, 77, 80, 95, 10};
        addData(data1, "Portfolio A", 2024, 1);

        Data data = new Data();

        data.getSymbolName("APPLE");

        String[][] symbols = data.getSymbolPrice("AAPL", "2020", "2024");

        News news = new News();
        news.getNews();
    }

    public void addData(int[] data, String name, int year, int startMonth)
    {
        String[] months = {"jan","feb","mar","apr","may","jun","jul","aug","sep","oct","nov","dec"};
        XYChart.Series<String,Number>[] series = new XYChart.Series[data.length];

        int totalAmountOfYears = data.length / 12 == 0 ? 1 : data.length / 12 + 1;
        int finalMonth = startMonth + data.length - 2;

        System.out.printf("[GUI - addData] Total amount of years: %d\n", totalAmountOfYears);

        System.out.printf("[GUI - addData] startMonth: %d, data Length: %d\n", startMonth, data.length);
        for(int i = startMonth; i <= finalMonth; i++)
        {
            series[i- startMonth] = new XYChart.Series<>();
            series[i- startMonth].getData().add(new XYChart.Data<>(months[i - 1], data[i - startMonth]));
            System.out.printf("[GUI - addData] adding data: %s %d\n", months[i - 1], data[i - startMonth]);
            series[i- startMonth].getData().add(new XYChart.Data<>(months[i], data[i - startMonth + 1]));
            System.out.printf("[GUI - addData] adding data: %s %d\n", months[i], data[i - startMonth + 1]);
            lineChart.getData().add(series[i- startMonth]);

            String color = "";
            if(data[i - startMonth] < data[i - startMonth + 1])
            {
                color = "#16c745"; // green
            } else {
                color = "#ff0000"; // red
            }


            XYChart.Series<String, Number> finalSeries = series[i - startMonth];    //convert to final for use in lambda
            String finalColor = color;
            Platform.runLater(() ->
            {
                Node seriesNode = finalSeries.getNode();
                if (seriesNode != null)
                {
                    Node line = seriesNode.lookup(".chart-series-line");
                    if (line != null)
                    {

                        line.setStyle("-fx-stroke: " + finalColor + ";");
                    }

                    // Also color individual data nodes (symbols)
                    for (XYChart.Data<String, Number> d : finalSeries.getData())
                    {
                        Node symbol = d.getNode();
                        if (symbol != null)
                        {
                            // Fill and stroke for the symbol; adjust radius via CSS if desired
                            symbol.setStyle("-fx-background-color: rgba(0,0,0,0), rgba(0,0,0,0); -fx-border-color: rgba(0,0,0,0);");
                        }
                    }
                }
            });
        }
    }
}









//    public void addData(int[] data, String name, int year, int startMonth)
//    {
//        String[] months = {"jan","feb","mar","apr","may","jun","jul","aug","sep","oct","nov","dec"};
//        XYChart.Series<String,Number> series;
//
//        int length = data.length;
//
//        // Convert to 0-based month index for arrays
//        startMonth --;
//
//        int index = 0;
//        int k = 0; // year
//        int monthStart;
//
//
//        while (index < length) {
//            series = new XYChart.Series<>();
//            int currentYear = year + k;
//            series.setName(name + ": " + currentYear);
//
//            if (k == 0)
//            {
//                monthStart = startMonth;
//            }
//            else
//            {
//                monthStart = 0;
//            }
//
//            int monthsInYear = Math.min(12 - monthStart, length - index); // Calculate how many months to add for this year
//
//            System.out.printf("year %d monthStart: %d months to add: %d\n", currentYear, monthStart, monthsInYear);
//
//            for (int m = 0; m < monthsInYear; m++) {
//                int monthIndex = monthStart + m;
//                int value = data[index];
//                series.getData().add(new XYChart.Data<>(months[monthIndex], value));
//                System.out.printf("Adding data: %s %d (dataIndex=%d)\n", months[monthIndex], value, index);
//
//                // advance index
//                index++;
//            }
//
//            if (!series.getData().isEmpty())
//            {
//                lineChart.getData().add(series);
//                System.out.printf("Added series for year %d\n", currentYear);
//
//                String color; // default blue
//                if(index != 0)
//                {
//                    color = "#16c745"; // green
//                    System.out.printf("Index is %d, setting color to %s.\n", index, color);
//                } else
//                {
//                    System.out.print("Index is zero, setting default color.\n");
//                    color = "";
//                }
//
//                XYChart.Series<String, Number> finalSeries = series;    //convert to final for use in lambda
//                Platform.runLater(() ->
//                {
//                    Node seriesNode = finalSeries.getNode();
//                    if (seriesNode != null)
//                    {
//                        Node line = seriesNode.lookup(".chart-series-line");
//                        if (line != null)
//                        {
//
//                            line.setStyle("-fx-stroke: " + color + ";");
//                        }
//
//                        // Also color individual data nodes (symbols)
//                        for (XYChart.Data<String, Number> d : finalSeries.getData()) {
//                            Node symbol = d.getNode();
//                            if (symbol != null) {
//                                // Fill and stroke for the symbol; adjust radius via CSS if desired
//                                symbol.setStyle("-fx-background-color: rgba(0,0,0,0)," + color + "; -fx-border-color: rgba(0,0,0,0);");
//                            }
//                        }
//                    }
//
//                });
//            }
//
//            k++;
//        }
//    }
//}
