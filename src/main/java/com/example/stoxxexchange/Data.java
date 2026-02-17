package com.example.stoxxexchange;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import jakarta.json.Json;            // Geändert: javax -> jakarta
import jakarta.json.JsonObject;      // Geändert: javax -> jakarta
import jakarta.json.JsonReader;      // Geändert: javax -> jakarta
import jakarta.json.JsonArray;       // Geändert: javax -> jakarta

import java.security.Key;
import java.util.*;
import java.io.StringReader;

public class Data
{
    private String finnhubAPIKey = "d5suolhr01qtkd5gajigd5suolhr01qtkd5gajj0";
    private String alphaVantageAPIKey = "BTU5EKWIEMWAXLL3";

    public String[] getSymbolName(String input)
    {
        String URL_US = "https://finnhub.io/api/v1/search?q=" + input + "&exchange=US&token=" + finnhubAPIKey;
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL_US))
                .build();
        try
        {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("[Data-getSymbolName] Status Code: " + response.statusCode());
            System.out.println("[Data-getSymbolName] Response Body: " + response.body());

            try (JsonReader reader = Json.createReader(new java.io.StringReader(response.body())))
            {
                JsonObject jsonObject = reader.readObject();
                JsonArray results = jsonObject.getJsonArray("result");
                int count = jsonObject.getInt("count", 0);

                if (results == null || results.isEmpty() || count == 0)
                {
                    System.out.println("[Data-getSymbolName] No results found.\n");
                    return new String[0];
                }

                String[] out = new String[count * 2];
                System.out.printf("[Data-getSymbolName] Total results: %d (array Size: %d)\n", count, out.length);
                for (int i = 0; i < count * 2; i = i + 2)
                {
                    JsonObject item = results.getJsonObject(i / 2);
                    String symbol = item.getString("symbol", "");
                    String description = item.getString("description", "");
                    out[i] = symbol;
                    out[i + 1] = description;
                }

                for (int i = 0; i < count * 2; i = i + 2)
                {
                    System.out.printf("[Data-getSymbolName] Symbol (%d): %s\n", i, out[i]);
                    System.out.printf("[Data-getSymbolName] Name (%d): %s\n", i + 1, out[i + 1]);
                }

                reader.close();
                return out;
            }

        } catch (Exception e)
        {
            e.printStackTrace();
        }

        return null;
    }

    public String[][] getSymbolPrice(String symbol, String startYear, String endYear)
    {
        String URL_US = "https://www.alphavantage.co/query?function=TIME_SERIES_MONTHLY&symbol=" + symbol + "&apikey=" + alphaVantageAPIKey;
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL_US))
                .build();

        try
        {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("[Data-getSymbolPrice] Status Code: " + response.statusCode());

            try (JsonReader reader = Json.createReader(new java.io.StringReader(response.body())))
            {
                JsonObject jsonObject = reader.readObject();
                JsonObject results = jsonObject.getJsonObject("Monthly Time Series");
                int count = results.size();


                java.util.List<String> sortedKeys = new java.util.ArrayList<>(results.keySet());
                java.util.Collections.sort(sortedKeys);

                if (results == null || results.isEmpty() || count == 0)
                {
                    System.out.println("[Data-getSymbolName] No results found.\n");
                    return new String[0][0];
                }

                System.out.printf("[Data-getSymbolPrice] Total results: %d\n", count);

                String year = startYear;
                List<String> keys = new ArrayList<>();

                while (year.compareTo(endYear) <= 0)
                {
                    for (String key : results.keySet())
                    {
                        if (key.startsWith(year))
                        {
                            System.out.printf("[Data-getSymbolPrice] Found key: %s\n", key);
                            keys.add(key);
                        }
                    }

                    Collections.sort(keys);

                    year = String.valueOf(Integer.parseInt(year) + 1);
                }

                String[][] out = new String[keys.size()][6];

                for (int i = 0; i < keys.size(); i++)
                {
                    String dateKey = keys.get(i);
                    JsonObject priceData = results.getJsonObject(dateKey);
                    String openPrice = priceData.getString("1. open", "N/A");
                    String closePrice = priceData.getString("4. close", "N/A");
                    String highPrice = priceData.getString("2. high", "N/A");
                    String lowPrice = priceData.getString("3. low", "N/A");
                    String volume = priceData.getString("5. volume", "N/A");
                    System.out.printf("[Data-getSymbolPrice] Date: %s, Open Price: %s, Close Price: %s, High Price: %s, Low Price: %s, Volume: %s\n",
                            dateKey, openPrice, closePrice, highPrice, lowPrice, volume);
                    out[i][0] = dateKey;
                    out[i][1] = openPrice;
                    out[i][2] = closePrice;
                    out[i][3] = highPrice;
                    out[i][4] = lowPrice;
                    out[i][5] = volume;

                }


                reader.close();
                return out;

            } catch (Exception e)
            {
                e.printStackTrace();
            }
            return null;
        } catch (Exception e)
        {
            e.printStackTrace();
        }
        return null;
    }

}
