package com.example.stoxxexchange;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import jakarta.json.Json;            // Geändert: javax -> jakarta
import jakarta.json.JsonObject;      // Geändert: javax -> jakarta
import jakarta.json.JsonReader;      // Geändert: javax -> jakarta
import jakarta.json.JsonArray;       // Geändert: javax -> jakarta
import javafx.collections.*;

import java.security.Key;
import java.util.*;
import java.io.StringReader;


public class News
{
    private String finnhubAPIKey = "d5suolhr01qtkd5gajigd5suolhr01qtkd5gajj0";

    public String[][] getNews() // return: source; headline; summary; url;
    {
        String URL_US = "https://finnhub.io/api/v1/news?category=general&token=" + finnhubAPIKey;
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL_US))
                .build();

        try
        {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("[News-getNews(1)] Status Code: " + response.statusCode());
            System.out.println("[News-getNews(1)] Response Body: " + response.body());

            try (JsonReader reader = Json.createReader(new java.io.StringReader(response.body())))
            {
                JsonArray jsonArray = reader.readArray();
                int count = jsonArray.size();

                if (jsonArray == null || jsonArray.isEmpty() || count == 0)
                {
                    System.out.println("[News-getNews(1)] No news found.\n");
                    return new String[0][0];
                }

                String[][] out = new String[count][4];
                System.out.printf("[News-getNews(1)] Total news: %d (array Size: %d)\n", count, out.length);
                for (int i = 0; i < count; i++)
                {
                    JsonObject item = jsonArray.getJsonObject(i);
                    String source = item.getString("source", "");
                    String headline = item.getString("headline", "");
                    String summary = item.getString("summary", "");
                    String url = item.getString("url", "");
                    out[i][0] = source;
                    out[i][1] = headline;
                    out[i][2] = summary;
                    out[i][3] = url;
                }

                return out;
            }
        }
        catch (Exception e)
        {
            System.out.println("[News-getNews(1)] Error: " + e.getMessage());
            return new String[0][0];
        }

    }

    public ObservableList<String> getNewsHeadlines() {
        String[][] newsData = getNews();
        ObservableList<String> headlines = FXCollections.observableArrayList();

        for (String[] newsItem : newsData) {
            if (newsItem.length > 1) { // Sicherstellen, dass die Headline vorhanden ist
                headlines.add(newsItem[1]); // Index 1 enthält die Headline
            }
        }

        return headlines;
    }


    public String[][] getNews(String symbol, String start, String end) // return: source; headline; summary; url;
    {
        String URL_US = "https://finnhub.io/api/v1/company-news?symbol=" + symbol + "&from=" + start + "&to=" + end + "&token=" + finnhubAPIKey;
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL_US))
                .build();

        try
        {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("[News-getNews(2)] Status Code: " + response.statusCode());

            try (JsonReader reader = Json.createReader(new java.io.StringReader(response.body())))
            {
                JsonArray jsonArray = reader.readArray();
                int count = jsonArray.size();

                if (jsonArray == null || jsonArray.isEmpty() || count == 0)
                {
                    System.out.println("[News-getNews(2)] No news found.\n");
                    return new String[0][0];
                }

                String[][] out = new String[count][4];
                System.out.printf("[News-getNews(2)] Total news: %d (array Size: %d)\n", count, out.length);

                for (int i = 0; i < count; i++)
                {
                    JsonObject item = jsonArray.getJsonObject(i);
                    String source = item.getString("source", "");
                    String headline = item.getString("headline", "");
                    String summary = item.getString("summary", "");
                    String url = item.getString("url", "");
                    out[i][0] = source;
                    out[i][1] = headline;
                    out[i][2] = summary;
                    out[i][3] = url;
                }

                return out;
            }
        }
        catch (Exception e)
        {
            System.out.println("[News-getNews(2)] Error: " + e.getMessage());
            return new String[0][0];
        }

    }
}
