package com.example.stoxxexchange;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class Data
{
    private String finnhubAPIKey = "d5suolhr01qtkd5gajigd5suolhr01qtkd5gajj0";

    public String getSymbolName(String input)
    {
        String URL_EN = "https://finnhub.io/api/v1/search?q=" + input + "&exchange=US&token="+ finnhubAPIKey;
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL_EN))
                .build();
        try
        {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("Status Code: " + response.statusCode());
            System.out.println("Response Body: " + response.body());
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        return null;
    }
}
