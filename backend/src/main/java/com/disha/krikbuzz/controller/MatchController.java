package com.disha.krikbuzz.controller;

import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.disha.krikbuzz.entity.*;
import com.disha.krikbuzz.repository.*;
import com.disha.krikbuzz.service.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;

@RestController
@RequestMapping("/api/matches")
public class MatchController {
    private final MatchRepository matches;
    private final BallRepository balls;
    private final SimulatorService simulator;
    private final AuthService auth;
    private final PredictionRepository predictions;

    public MatchController(MatchRepository matches, BallRepository balls,
                           SimulatorService simulator, AuthService auth, PredictionRepository predictions) {
        this.matches = matches;
        this.balls = balls;
        this.simulator = simulator;
        this.auth = auth;
        this.predictions=predictions;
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
    record PredictionRequest(int innings, int over,
            @Pattern(regexp = "0-5|6-10|11\\+") String bucket) {}

    @PostMapping("/{id}/predictions")
    public Map<String, Object> predict(@PathVariable("id") String id,
            @Valid @RequestBody PredictionRequest r,
            @RequestHeader(name = "Authorization", required = false) String header) {
        User user = auth.requireUser(header);
        synchronized (simulator) { // no new ball while we check the lock
            Ball last = balls.findTopByMatchIdOrderBySeqDesc(id).orElseThrow(
                    () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No such match"));
            if (r.bucket() == null || r.innings() != last.getNextInnings() || r.over() != last.getNextOver()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Only the next over is open");
            }
            if (predictions.existsByUserIdAndMatchIdAndMatchNoAndInningsAndOverNo(
                    user.getId(), id, last.getNextMatchNo(), r.innings(), r.over())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Already predicted");
            }
            Prediction p = new Prediction();
            p.userId = user.getId();
            p.userName = user.getName();
            p.matchId = id;
            p.matchNo = last.getNextMatchNo();
            p.innings = r.innings();
            p.overNo = r.over();
            p.bucket = r.bucket();
            predictions.save(p);
        }
        return Map.of("saved", true);
    }

    @GetMapping("/{id}/leaderboard")
    public Map<String, Object> leaderboard(@PathVariable("id") String id) {
        return Map.of("leaderboard", predictions.leaderboard(id).stream().limit(10)
                .map(row -> Map.of("name", row[0], "points", row[1])).toList());
    }
}
