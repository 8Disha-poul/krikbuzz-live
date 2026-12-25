package com.disha.krikbuzz.controller;

import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.disha.krikbuzz.entity.*;
import com.disha.krikbuzz.repository.ChatRepository;
import com.disha.krikbuzz.service.*;

@RestController
@RequestMapping("/api/matches/{id}/chat")
public class ChatController {
    private final ChatRepository chats;
    private final AuthService auth;
    private final BallHub hub;
    private final Map<Long, Deque<Long>> recent = new HashMap<>(); // user id -> send times
    private final GeminiService gemini;
    
    public ChatController(ChatRepository chats, AuthService auth, BallHub hub,GeminiService gemini) {
        this.chats = chats;
        this.auth = auth;
        this.hub = hub;
        this.gemini=gemini;
    }

    record ChatRequest(String text) {}

    @GetMapping
    public Map<String, Object> history(@PathVariable("id") String id) {
        return Map.of("messages", chats.findTop20ByMatchIdOrderByIdDesc(id));
    }

    @PostMapping
    public ChatMessage send(@PathVariable("id") String id, @RequestBody ChatRequest r,
            @RequestHeader(name = "Authorization", required = false) String header) {
        User user = auth.requireUser(header);
        if (r.text() == null || r.text().isBlank() || r.text().length() > 200) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message must be 1-200 characters");
        }
        checkRate(user.getId());
        if (gemini.isAbusive(r.text())) {
            throw new ResponseStatusException(HttpStatusCode.valueOf(422), "Message blocked");
        }
        
        ChatMessage m = new ChatMessage();
        m.matchId = id;
        m.userName = user.getName();
        m.text = r.text();
        chats.save(m);
        hub.sendToMatch(m.matchId, m);
        return m;
    }

    // at most 5 messages in any 10 seconds
    private synchronized void checkRate(Long userId) {
        long now = System.currentTimeMillis();
        Deque<Long> times = recent.computeIfAbsent(userId, k -> new ArrayDeque<>());
        while (!times.isEmpty() && now - times.peekFirst() >= 10_000) times.pollFirst();
        if (times.size() >= 5) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Slow down");
        }
        times.addLast(now);
    }
}