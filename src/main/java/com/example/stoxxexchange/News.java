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

/*
 * StoxxExchange
 * Klasse: News
 * Entwickelt von: Jakob
 * Beschreibung: Diese Klasse ist für die Interaktion mit der Finnhub API zuständig, um Nachrichten abzurufen. Es gibt zwei Methoden:
 * 1. getNews(): Diese Methode ruft allgemeine Nachrichten ab, ohne einen Symbol. Sie gibt ein 2D-Array zurück, das die Quelle, Überschrift, Zusammenfassung und URL jeder Nachricht enthält.
 * 2. getNews(String symbol, String start, String end): Diese Methode ruft Nachrichten für ein bestimmtes Symbol und einen bestimmten Zeitraum ab. Sie nimmt das Symbol, das Startdatum
 */

public class News
{
    private final String finnhubAPIKey = "d5suolhr01qtkd5gajigd5suolhr01qtkd5gajj0";

    // Funktion zum Abrufen von allgemeinen Nachrichten (ohne Symbolfilter)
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

                if (jsonArray.isEmpty())
                {
                    System.out.println("[News-getNews(1)] No news found.\n");
                    return new String[0][0];
                }

                String[][] out = new String[count][4];
                System.out.printf("[News-getNews(1)] Total news: %d (array Size: %d)\n", count, out.length);

                for (int i = 0; i < count; i++)
                {
                    JsonObject item = jsonArray.getJsonObject(i);

                    // benötigte Felder extrahieren, mit Default-Werten falls sie fehlen
                    String source = item.getString("source", "");
                    String headline = item.getString("headline", "");
                    String summary = item.getString("summary", "");
                    String url = item.getString("url", "");

                    // extrahierte Werte in das Ausgabe-Array einfügen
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

    // Funktion zum Abrufen von Nachrichten für ein bestimmtes Symbol und Zeitraum (Polymorphe Methode)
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

                if (jsonArray.isEmpty())
                {
                    System.out.println("[News-getNews(2)] No news found.\n");
                    return new String[0][0];
                }

                String[][] out = new String[count][4];
                System.out.printf("[News-getNews(2)] Total news: %d (array Size: %d)\n", count, out.length);

                for (int i = 0; i < count; i++)
                {
                    // benötigte Felder extrahieren, mit Default-Werten falls sie fehlen
                    JsonObject item = jsonArray.getJsonObject(i);
                    String source = item.getString("source", "");
                    String headline = item.getString("headline", "");
                    String summary = item.getString("summary", "");
                    String url = item.getString("url", "");

                    // extrahierte Werte in das Ausgabe-Array einfügen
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
