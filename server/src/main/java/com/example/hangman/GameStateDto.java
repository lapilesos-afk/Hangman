package com.example.hangman;

public class GameStateDto {
    public String masked;
    public int wrong;
    public int maxWrong;
    public boolean won;
    public boolean lost;

    public GameStateDto() {}

    public GameStateDto(String masked, int wrong, int maxWrong, boolean won, boolean lost) {
        this.masked = masked;
        this.wrong = wrong;
        this.maxWrong = maxWrong;
        this.won = won;
        this.lost = lost;
    }
}
