package com.example.hangman.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.swing.*; 
import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class HangmanPanel extends JPanel {
    private final String serverUrl;
    private String masked = "";
    private int wrong = 0;
    private int maxWrong = 6;
    private boolean won = false;
    private boolean lost = false;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
    private final ObjectMapper mapper = new ObjectMapper();

    public HangmanPanel(String serverUrl) {
        this.serverUrl = serverUrl;
        Timer t = new Timer(800, e -> fetchState());
        t.start();
    }

    public void sendGuess(char c) {
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(serverUrl + "/api/guess?letter=" + c))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .timeout(Duration.ofSeconds(2))
                    .build();
            client.sendAsync(req, HttpResponse.BodyHandlers.discarding());
        } catch (Exception ex) {
            // ignore
        }
    }

    public void sendRestart() {
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(serverUrl + "/api/restart"))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .timeout(Duration.ofSeconds(2))
                    .build();
            client.sendAsync(req, HttpResponse.BodyHandlers.discarding());
        } catch (Exception ex) {
            // ignore
        }
    }

    public boolean isWon() { return won; }
    public boolean isLost() { return lost; }

    private void fetchState() {
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(serverUrl + "/api/state"))
                    .GET()
                    .timeout(Duration.ofSeconds(2))
                    .build();
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() == 200) {
                JsonNode n = mapper.readTree(resp.body());
                masked = n.get("masked").asText();
                wrong = n.get("wrong").asInt();
                maxWrong = n.get("maxWrong").asInt();
                won = n.get("won").asBoolean();
                lost = n.get("lost").asBoolean();
                repaint();
            }
        } catch (IOException | InterruptedException ex) {
            // ignore
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        int w = getWidth();
        int h = getHeight();
        // draw masked word
        g2.setFont(new Font("Monospaced", Font.BOLD, 28));
        g2.drawString(masked, 20, h - 60);

        // draw gallows
        int baseY = h - 100;
        g2.setStroke(new BasicStroke(4));
        g2.drawLine(100, baseY, 260, baseY); // base
        g2.drawLine(180, baseY, 180, baseY - 200); // pole
        g2.drawLine(180, baseY - 200, 320, baseY - 200); // beam
        g2.drawLine(320, baseY - 200, 320, baseY - 170); // rope

        // draw parts according to wrong
        int parts = Math.min(wrong, maxWrong);
        // head
        if (parts >= 1) g2.drawOval(300, baseY - 170, 40, 40);
        // body
        if (parts >= 2) g2.drawLine(320, baseY - 130, 320, baseY - 80);
        // left arm
        if (parts >= 3) g2.drawLine(320, baseY - 120, 290, baseY - 100);
        // right arm
        if (parts >= 4) g2.drawLine(320, baseY - 120, 350, baseY - 100);
        // left leg
        if (parts >= 5) g2.drawLine(320, baseY - 80, 300, baseY - 40);
        // right leg
        if (parts >= 6) g2.drawLine(320, baseY - 80, 340, baseY - 40);

        // status
        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        if (won) g2.drawString("You won! Press any key to restart.", 20, 30);
        if (lost) g2.drawString("You lost! Press any key to restart.", 20, 30);
    }
}
