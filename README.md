# StoxxExchange
JavaFX desktop app that provides stock market data visualization and news aggregation.
This project is part of IT Class year 12.

## Features

### Stock Search
- Search any stock by its ticker symbol or company name.
- Select custom time ranges for stock data (e.g. 2000-2010).

### Stock Data Visualization
- View historical stock price data in a Candlestick chart.
- Hover over any Candle for OHLC data.
- view multiple stocks on the same chart for comparison.

### News Aggregation
- View general market news.
- View news specific to the selected stock.
- Click on news headlines to read the full article in your browser.

## Technologies Used
- JavaFX 21
- Maven
- Finnhub API for stock data and news (https://finnhub.io/)
- Alpha Vantage API for historical stock data (https://www.alphavantage.co/)

## Setup Instructions

### Prerequisites
- Java 21 or higher
- Maven 3.9+
- API keys for Finnhub and Alpha Vantage (define in Data.java)
- Internet connection for API access

### Installation
```bash
# Get Code
git clone https://github.com/CookieClexer/StoxxExchange
cd StoxxExchange

# Install Dependencies and Compile
./mvnw clean compile # Linux/Mac
mvnw.cmd clean compile # Windows

# Run the Application
./mvnw javafx:run # Linux/Mac
mvnw.cmd javafx:run # Windows
```

## Credits
This was a Group project with @realcyrez (https://github.com/realcyrez)

Candle chart implementation by: zemlyakov on GitHub (https://github.com/zemlyakov/candlestick-chart-java-fx)