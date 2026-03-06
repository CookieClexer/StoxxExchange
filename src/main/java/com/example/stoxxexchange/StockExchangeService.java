package com.example.stoxxexchange;

/*
 * StoxxExchange
 * Klasse: StockExchangeService
 * Entwickelt von: Kenny und Jakob
 * Beschreibung: Diese Klasse dient als Service-Schicht, die die Funktionen der Data-, News- und Browser-Klassen kapselt.
 * Sie bietet Methoden, um Aktien-Symbole zu suchen, Aktienkursdaten abzurufen, allgemeine und aktienbezogene Nachrichten zu erhalten und URLs im Browser zu öffnen.
 * Diese Klasse ermöglicht es der Main-Klasse, auf diese Funktionen zuzugreifen, ohne sich um die Details der Implementierung kümmern zu müssen.
 */

public class StockExchangeService {

    // Objekte der Klassen definieren.
    private final Data data;
    private final News news;
    private final Browser browser;

    public StockExchangeService(Data data, News news, Browser browser) {
        // Konstruktor, um die Objekte, welche in der Main-Klasse erstellt wurden, zu übergeben.
        this.data = data;
        this.news = news;
        this.browser = browser;
    }

    // Funktio, um nach den Aktion-Symbolen zu suchen, welche in der Data-Klasse per API gesucht werden.
    public String[] searchStockSymbols(String input) {
        return data.getSymbolName(input);
    }

    // Funktion, um die Aktienkursdaten für ein bestimmtes Symbol und einen bestimmten Zeitraum zu erhalten.
    public String[][] getStockPriceData(String symbol, String startYear, String endYear) {
        return data.getSymbolPrice(symbol, startYear, endYear);
    }

    // Funktion, um die allgemeinen Nachrichten zu erhalten.
    public String[][] getGeneralNews() {
        return news.getNews();
    }

    // Funktion, um die Aktienbezogenen Nachrichten für ein bestimmtes Symbol und einen bestimmten Zeitraum zu erhalten.
    public String[][] getStockNews(String symbol, String startDate, String endDate) {
        return news.getNews(symbol, startDate, endDate);
    }

    // Funktion, um eine URL im Browser zu öffnen.
    public void openUrlInBrowser(String url) {
        browser.loadSite(url);
    }
}
