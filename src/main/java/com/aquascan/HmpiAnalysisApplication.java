package com.aquascan;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.awt.Desktop;
import java.net.URI;

@SpringBootApplication
public class HmpiAnalysisApplication {
    public static void main(String[] args) {
        SpringApplication.run(HmpiAnalysisApplication.class, args);

        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI("http://localhost:8080/"));
            } else {
                System.out.println("Open manually: http://localhost:8080/");
            }
        } catch (Exception e) {
            System.out.println("Browser auto-open failed: " + e.getMessage());
        }
    }
}
