Server (Spring Boot)

Run from PowerShell:

    cd server; mvn spring-boot:run

Endpoints:
- GET /api/state - returns JSON game state
- POST /api/guess?letter=A - submit a guess
- POST /api/restart - restart the game

Browser client:
 - A simple web client is served from the server root. After starting the server open:
     http://localhost:8080/
 - The page shows the hangman drawing, the masked word, and an on-screen keyboard. Type letters or click buttons to play.
