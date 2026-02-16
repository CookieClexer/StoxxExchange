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


public class News
{
    private String finnhubAPIKey = "d5suolhr01qtkd5gajigd5suolhr01qtkd5gajj0";

    public String[][] getNews()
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
        }
        catch (Exception e)
        {
            System.out.println("[News-getNews(1)] Error: " + e.getMessage());
            return new String[0][0];
        }

        return null;
    }

}
