package com.disha.krikbuzz.controller;

import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.disha.krikbuzz.entity.*;
import com.disha.krikbuzz.repository.*;
import com.disha.krikbuzz.service.*;

@RestController
@RequestMapping("/api/matches")
public class MatchController {
    private final MatchRepository matches;
    private final BallRepository balls;
    private final SimulatorService simulator;
    private final AuthService auth;

    public MatchController(MatchRepository matches, BallRepository balls,
                           SimulatorService simulator, AuthService auth) {
        this.matches = matches;
        this.balls = balls;
        this.simulator = simulator;
        this.auth = auth;
    }

    @GetMapping
    public List<Match> all() {
        return matches.findAll();
    }

    @GetMapping("/{id}/balls")
    public Map<String, Object> balls(@PathVariable("id") String id,
            @RequestParam(name = "since", defaultValue = "0") long since) {
        return Map.of("balls", balls.findByMatchIdAndSeqGreaterThanOrderBySeq(id, since));
    }

    @PostMapping("/{id}/simulate")
    public Ball simulate(@PathVariable("id") String id,
            @RequestHeader(name = "Authorization", required = false) String header) {
        if (!auth.requireUser(header).getRole().equals("admin")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin only");
        }
        if (!matches.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No such match");
        }
        return simulator.nextBall(id);
    }
}
