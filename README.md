Hangman - simple client/server game

This workspace contains two separate Java projects:
- server: Spring Boot server that manages the game state and exposes REST endpoints
- client: Java Swing client that connects to the server, draws the hangman, and sends guesses

Run both on the same machine (Windows PowerShell):

1. Start the server

   cd server; mvn spring-boot:run

2. Start the client (in a new PowerShell window)

   cd client; mvn exec:java

Controls: focus the client window and type letters to guess. After win/loss press any key to restart the game.
