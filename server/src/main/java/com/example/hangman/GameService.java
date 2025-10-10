package com.example.hangman;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class GameService {
    private GameState current;
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

    public GameService() {
        startNew();
    }

    public synchronized void startNew() {
        String[] words = {"JAVA", "SPRING BOOT", "ANGULAR", "SOCKET"};
        String word = words[(int)(Math.random() * words.length)];
        current = new GameState(word);
        notifyListeners();
    }

    public synchronized boolean guess(char c) {
        boolean res = current.guess(c);
        notifyListeners();
        return res;
    }

    public synchronized GameState getState() { return current; }

    public void addListener(Runnable r) { listeners.add(r); }
    public void removeListener(Runnable r) { listeners.remove(r); }

    private void notifyListeners() {
        for (Runnable r : listeners) {
            try { r.run(); } catch (Exception ignored) {}
        }
    }
}
