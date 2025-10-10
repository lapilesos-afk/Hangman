package com.example.hangman;

import java.util.HashSet;
import java.util.Set;

public class GameState {
    private final String word;
    private final Set<Character> guessed = new HashSet<>();
    private int wrongGuesses = 0;
    private final int maxWrong = 6;

    public GameState(String word) {
        this.word = word.toUpperCase();
    }

    public synchronized boolean guess(char c) {
        c = Character.toUpperCase(c);
        if (guessed.contains(c)) return false;
        guessed.add(c);
        if (word.indexOf(c) >= 0) {
            return true;
        } else {
            wrongGuesses++;
            return false;
        }
    }

    public synchronized String getMasked() {
        StringBuilder sb = new StringBuilder();
        for (char ch : word.toCharArray()) {
            if (guessed.contains(ch)) sb.append(ch);
            else if (ch == ' ') sb.append(' ');
            else sb.append('_');
            sb.append(' ');
        }
        return sb.toString().trim();
    }

    public synchronized int getWrongGuesses() { return wrongGuesses; }
    public int getMaxWrong() { return maxWrong; }
    public synchronized boolean isWon() { return !getMasked().contains("_"); }
    public synchronized boolean isLost() { return wrongGuesses >= maxWrong; }
}
