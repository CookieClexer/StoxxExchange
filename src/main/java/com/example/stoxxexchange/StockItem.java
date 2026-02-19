package com.example.stoxxexchange;

class StockItem {
    private final String symbol;
    private final String name;

    public StockItem(String symbol, String name) {
        this.symbol = symbol;
        this.name = name;
    }

    public String getSymbol() { return symbol; }
    public String getName() { return name; }

    @Override
    public String toString() { return name; } // This makes the dropdown show the name
}