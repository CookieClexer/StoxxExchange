package com.example.stoxxexchange;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
/*import javax.json.Json;
import javax.json.JsonObject;
import javax.json.JsonReader;
import javax.json.JsonArray; */

import jakarta.json.Json;            // Geändert: javax -> jakarta
import jakarta.json.JsonObject;      // Geändert: javax -> jakarta
import jakarta.json.JsonReader;      // Geändert: javax -> jakarta
import jakarta.json.JsonArray;       // Geändert: javax -> jakarta
import java.util.*;
import java.io.StringReader;

public class Data
{
    private String finnhubAPIKey = "d5suolhr01qtkd5gajigd5suolhr01qtkd5gajj0";
    private String alphaVantageAPIKey = "BTU5EKWIEMWAXLL3";

    public String[] getSymbolName(String input)
    {
        String URL_EN = "https://finnhub.io/api/v1/search?q=" + input + "&exchange=US&token="+ finnhubAPIKey;
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL_EN))
                .build();
        try
        {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("[Data-getSymbolName] Status Code: " + response.statusCode());
            System.out.println("[Data-getSymbolName] Response Body: " + response.body());

            try (JsonReader reader = Json.createReader(new java.io.StringReader(response.body())))
            {
                JsonObject jsonObject = reader.readObject();
                JsonArray results = jsonObject.getJsonArray("result"); //jsonObject.getJsonArray("result");
                int count = jsonObject.getInt("count", 0);

                if (results == null || results.isEmpty() || count == 0)
                {
                    System.out.println("[Data-getSymbolName] No results found.\n");
                    return new String[0];
                }

                String[] out = new String[count * 2];
                System.out.printf("[Data-getSymbolName] Total results: %d (array Size: %d)\n", count, out.length);
                for (int i = 0; i < count*2; i = i+2)
                {
                    JsonObject item = results.getJsonObject(i/2);
                    String symbol = item.getString("symbol", "");
                    String description = item.getString("description", "");
                    out[i] = symbol;
                    out[i+1] = description;
                }

                for (int i = 0; i < count*2; i = i+2)
                {
                    System.out.printf("[Data-getSymbolName] Symbol (%d): %s\n", i, out[i]);
                    System.out.printf("[Data-getSymbolName] Name (%d): %s\n", i+1, out[i+1]);
                }

                reader.close();
                return out;
            }

        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        return null;
    }

    public String[] getSymbolPrice(String symbol, String startYear, String endYear) // Yearly
    {
        String URL_EN = "https://www.alphavantage.co/query?function=TIME_SERIES_MONTHLY&symbol="+ symbol +"&apikey="+ alphaVantageAPIKey;
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL_EN))
                .build();

        try
        {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("[Data-getSymbolName] Status Code: " + response.statusCode());
            //System.out.println("[Data-getSymbolName] Response Body: " + response.body());

            try (JsonReader reader = Json.createReader(new java.io.StringReader(response.body())))
            {
                JsonObject jsonObject = reader.readObject();

                //JsonArray results = jsonObject.getJsonArray("Monthly Time Series"); //jsonObject.getJsonArray("result");
                JsonObject results = jsonObject.getJsonObject("Monthly Time Series");
                int count = results.size();

                String minDate = startYear + "-01-01";
                String maxDate = endYear + "-12-31";

                List<String> filteredOpen = new ArrayList<>();

                java.util.List<String> sortedKeys = new java.util.ArrayList<>(results.keySet());
                java.util.Collections.sort(sortedKeys);

                JsonObject resultobj = results.getJsonObject("2026-02-05");

                System.out.printf("[Data-getSymbolName] Total results: %d\n", count);
                String openPrice = resultobj.getString("1. open", "N/A");
                System.out.printf("[Data-getSymbolName] StartDate: %s\n", openPrice);

                reader.close();

                /*if (results == null || results.isEmpty() || count == 0)
                {
                    System.out.println("[Data-getSymbolName] No results found.\n");
                    return new String[0];
                }

                String[] out = new String[count * 2];
                System.out.printf("[Data-getSymbolName] Total results: %d (array Size: %d)\n", count, out.length);
                for (int i = 0; i < count*2; i = i+2)
                {
                    JsonObject item = results.getJsonObject(i/2);
                    String symbol = item.getString("symbol", "");
                    String description = item.getString("description", "");
                    out[i] = symbol;
                    out[i+1] = description;
                }

                for (int i = 0; i < count*2; i = i+2)
                {
                    System.out.printf("[Data-getSymbolName] Symbol (%d): %s\n", i, out[i]);
                    System.out.printf("[Data-getSymbolName] Name (%d): %s\n", i+1, out[i+1]);
                }

                return out; */

                reader.close();
            }

        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        return null;
    }
}
