package com.example.stoxxexchange;

import javafx.scene.Scene;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

import java.awt.*;
import java.net.URI;

public class Browser
{
    WebView webView = new WebView();
    Scene browserScene = new Scene(webView, 800, 600);

    public Browser(Stage browserStage) {
        browserStage.setMaximized(true);
        browserStage.setScene(browserScene);
        browserStage.setTitle("Browser");
        webView.getEngine().setUserAgent(
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36"
        );
    }

    public void loadSite(String url, Stage browserStage)
    {
        System.out.println("[Browser-loadSite] Loading URL: " + url);

        String os = System.getProperty("os.name").toLowerCase();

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
