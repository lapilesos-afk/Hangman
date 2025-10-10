package com.example.hangman;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/api")
public class GameController {
    private final GameService service;
    private final CopyOnWriteArrayList<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public GameController(GameService service) {
        this.service = service;
    }

    @GetMapping("/state")
    public GameStateDto state() {
        GameState s = service.getState();
        return new GameStateDto(s.getMasked(), s.getWrongGuesses(), s.getMaxWrong(), s.isWon(), s.isLost());
    }

    @PostMapping("/guess")
    public ResponseEntity<?> guess(@RequestParam char letter) {
        service.guess(letter);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/restart")
    public ResponseEntity<?> restart() {
        service.startNew();
        return ResponseEntity.ok().build();
    }

    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        SseEmitter emitter = new SseEmitter(0L);
        emitters.add(emitter);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        Runnable r = () -> sendState(emitter);
        service.addListener(r);
        emitter.onCompletion(() -> service.removeListener(r));
        // send initial
        sendState(emitter);
        return emitter;
    }

    private void sendState(SseEmitter emitter) {
        try {
            emitter.send(state());
        } catch (IOException e) {
            emitters.remove(emitter);
        }
    }
}
