package com.example.stoxxexchange;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.json.JsonArray;

import java.util.*;

/*
 * StoxxExchange
 * Klasse: Data
 * Entwickelt von: Jakob
 * Beschreibung: Diese Klasse ist für die Datenbeschaffung zuständig. Sie enthält Methoden, um Aktien-Symbole und Namen zu suchen,
 * sowie historische Preisdaten für bestimmte Aktien zu erhalten. Die Klasse verwendet APIs von Finnhub und Alpha Vantage,
 * um die benötigten Informationen abzurufen. Alle API-Schlüssel sind in der Klasse definiert, und die Methoden verarbeiten die API-Antworten,
 * um die relevanten Daten zu extrahieren und zurückzugeben.
 */

public class Data
{
    private final String finnhubAPIKey = "d5suolhr01qtkd5gajigd5suolhr01qtkd5gajj0";
    private final String alphaVantageAPIKey = "BTU5EKWIEMWAXLL3";

    // Funktion: Sucht nach Aktien-Symbolen und Namen basierend auf der Benutzereingabe.
    public String[] getSymbolName(String input)
    {
        // API URL mit Suchbegriff und API-Schlüssel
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

            // Json-Parsing der API-Antwort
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

                // Extrahieren von Symbolen und Namen aus den Ergebnissen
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

    // Funktion: Holt historische Preisdaten für ein bestimmtes Aktien-Symbol und einen bestimmten Zeitraum.
    public String[][] getSymbolPrice(String symbol, String startYear, String endYear)
    {
        // API URL mit Symbol, Zeitraum und API-Schlüssel
        String URL_US = "https://www.alphavantage.co/query?function=TIME_SERIES_MONTHLY&symbol=" + symbol + "&apikey=" + alphaVantageAPIKey;
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL_US))
                .build();

        try
        {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("[Data-getSymbolPrice] Status Code: " + response.statusCode());

            // Json-Parsing der API-Antwort
            try (JsonReader reader = Json.createReader(new java.io.StringReader(response.body())))
            {
                JsonObject jsonObject = reader.readObject();
                JsonObject results = jsonObject.getJsonObject("Monthly Time Series");

                // Überprüfen, ob Ergebnisse vorhanden sind
                if (results.isEmpty())
                {
                    System.out.println("[Data-getSymbolName] No results found.\n");
                    return new String[0][0];
                }

                System.out.printf("[Data-getSymbolPrice] Total results: %d\n", results.size());

                String year = startYear;
                List<String> keys = new ArrayList<>();

                // Durchlaufen der Jahre im angegebenen Zeitraum und Sammeln der relevanten Schlüssel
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

                // Extrahieren der Preisdaten für die gesammelten Schlüssel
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

                    // Speichern der extrahierten Daten im Ausgabe-Array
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
        } catch (Exception e)
        {
            e.printStackTrace();
        }
        return null;
    }

}
