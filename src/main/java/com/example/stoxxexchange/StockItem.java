package com.example.stoxxexchange;

/*
 * StoxxExchange
 * Klasse: Browser
 * Entwickelt von: Kenny
 * Beschreibung: Diese Klasse repräsentiert ein Aktienitem mit einem Symbol und einem Namen.
 * Sie wird verwendet, um die Aktieninformationen in der Dropdown-Liste anzuzeigen.
 */

class StockItem {
    private final String symbol;
    private final String name;

    // Konstruktor, der Symbol und Name des Aktienitems initialisiert
    public StockItem(String symbol, String name) {
        this.symbol = symbol;
        this.name = name;
    }

    // getter-Methoden für Symbol und Name
    public String getSymbol() { return symbol; }
    public String getName() { return name; }

    @Override
    public String toString() { return name; } // This makes the dropdown show the name
}