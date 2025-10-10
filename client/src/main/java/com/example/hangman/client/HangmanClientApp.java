package com.example.hangman.client;

import com.fasterxml.jackson.databind.ObjectMapper;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.time.Duration;

public class HangmanClientApp {
    private static final String SERVER = "http://localhost:8080";
    private static final ObjectMapper M = new ObjectMapper();

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeLater(() -> createAndShow());
    }

    private static void createAndShow() {
        JFrame frame = new JFrame("Hangman Client");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        HangmanPanel panel = new HangmanPanel(SERVER);
        frame.add(panel);
        frame.setSize(600, 400);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        frame.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (panel.isWon() || panel.isLost()) {
                    panel.sendRestart();
                } else if (Character.isLetter(c)) {
                    panel.sendGuess(Character.toUpperCase(c));
                }
            }
        });
    }
}
