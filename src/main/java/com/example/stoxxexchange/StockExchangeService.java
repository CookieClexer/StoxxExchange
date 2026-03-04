package com.example.stoxxexchange;

import javafx.stage.Stage;

public class StockExchangeService {

    private final Data dataAccess;
    private final News newsAccess;
    private final Browser browserAccess;

    public StockExchangeService(Data dataAccess, News newsAccess, Browser browserAccess) {
        this.dataAccess = dataAccess;
        this.newsAccess = newsAccess;
        this.browserAccess = browserAccess;
    }

    public String[] searchStockSymbols(String searchQuery) {
        return dataAccess.getSymbolName(searchQuery);
    }

    public String[][] getStockPriceData(String symbol, String startYear, String endYear) {
        return dataAccess.getSymbolPrice(symbol, startYear, endYear);
    }

    public String[][] getGeneralNews() {
        return newsAccess.getNews();
    }

    public String[][] getStockNews(String symbol, String startDate, String endDate) {
        return newsAccess.getNews(symbol, startDate, endDate);
    }

    public void openUrlInBrowser(String url, Stage browserStage) {
        browserAccess.loadSite(url, browserStage);
    }
}
