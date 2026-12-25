package com.disha.krikbuzz.controller;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.disha.krikbuzz.service.*;

@RestController
public class AskController {
    private final AskService askService;
    private final AuthService auth;

    public AskController(AskService askService, AuthService auth) {
        this.askService = askService;
        this.auth = auth;
    }

    record AskRequest(String question) {}

    @PostMapping("/api/matches/{id}/ask")
    public Map<String, String> ask(@PathVariable("id") String id, @RequestBody AskRequest r,
            @RequestHeader(name = "Authorization", required = false) String header) {
        auth.requireUser(header);
        if (r.question() == null || r.question().isBlank() || r.question().length() > 200) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ask a question up to 200 characters");
        }
        return Map.of("answer", askService.answer(id, r.question()));
    }
}
