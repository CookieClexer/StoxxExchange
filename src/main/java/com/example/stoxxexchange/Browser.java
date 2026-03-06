package com.example.stoxxexchange;

/*
* StoxxExchange
* Klasse: Browser
* Entwickelt von: Kenny
* Beschreibung: Diese Klasse implementiert einen einfachen Browser, der URLs im Standard-Webbrowser des Betriebssystems öffnet.
* Wenn das Öffnen der URL fehlschlägt, wird ein eingebetteter WebView verwendet, um die Seite anzuzeigen.
*/


import javafx.scene.Scene;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

import java.awt.*;
import java.net.URI;

public class Browser
{
    // Browser-Fenster mit WebView
    WebView webView = new WebView();
    Scene browserScene = new Scene(webView, 800, 600);
    Stage browserStage;

    public Browser(Stage browserStage) {
        // bei initilisierung des Browsers wird das Fenster erstellt, aber nicht angezeigt
        browserStage.setMaximized(true);
        browserStage.setScene(browserScene);
        browserStage.setTitle("Browser");
        webView.getEngine().setUserAgent(
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36"
        );
        this.browserStage = browserStage;
    }

    public void loadSite(String url)
    {
        System.out.println("[Browser-loadSite] Loading URL: " + url);

        // Betriebssystem erkennen
        String os = System.getProperty("os.name").toLowerCase();

        // jeweils passenden Befehl zum Öffnen der URL im Standardbrowser ausführen
        try {
            if (os.contains("linux")) {
                // Linux: xdg-open verwenden
                Runtime.getRuntime().exec(new String[]{"xdg-open", url});
            } else if (os.contains("mac")) {
                // macOS
                Runtime.getRuntime().exec(new String[]{"open", url});
            } else if (os.contains("win")) {
                // Windows
                Runtime.getRuntime().exec(new String[]{"rundll32", "url.dll,FileProtocolHandler", url});
            } else {
                // Fallback: Desktop API
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(new URI(url));
                }
            }
        } catch (Exception e) {
            System.err.println("[Browser-loadSite] Fehler beim Öffnen der URL: " + e.getMessage());
            // Fallback: WebView verwenden
            webView.getEngine().load(url);
            browserStage.show();
        }
    }
}
