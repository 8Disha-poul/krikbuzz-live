package com.disha.krikbuzz.service;

import java.util.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.disha.krikbuzz.entity.Ball;
import com.disha.krikbuzz.repository.BallRepository;

@Service
public class CommentaryService {
    private final BallRepository balls;
    private final GeminiService gemini;
    private final BallHub hub;
    private long lastDone = -1;

    public CommentaryService(BallRepository balls, GeminiService gemini, BallHub hub) {
        this.balls = balls;
        this.gemini = gemini;
        this.hub = hub;
    }

    @Scheduled(fixedDelay = 12000)
    public void addCommentary() {
        Ball latest = balls.findTopByMatchIdOrderBySeqDesc("demo").orElse(null);
        if (latest == null) return;
        if (lastDone < 0 || latest.seq - lastDone > 12) lastDone = Math.max(0, latest.seq - 6);

        List<Ball> list = balls.findByMatchIdAndSeqGreaterThanOrderBySeq("demo", lastDone);
        Map<Long, String> lines = hub.hasFans("demo") ? askAi(list) : Map.of();

        for (Ball b : list) {
            b.commentary = lines.getOrDefault(b.seq, template(b));
            balls.save(b);
            hub.sendToMatch("demo", Map.of("type", "commentary", "seq", b.seq, "text", b.commentary));
            lastDone = b.seq;
        }
    }

    private Map<Long, String> askAi(List<Ball> list) {
        StringBuilder prompt = new StringBuilder(
                "Write one short, lively cricket commentary line (max 15 words) for each ball below. "
                + "Use only the given facts and do not mention any other numbers or events. "
                + "Reply with one line per ball as: id|commentary\n");
        for (Ball b : list) {
            prompt.append(b.seq + "|" + b.bowler + " to " + b.striker + ", " + result(b) + "\n");
        }
        Map<Long, String> lines = new HashMap<>();
        for (String line : gemini.ask(prompt.toString()).split("\n")) {
            String[] parts = line.split("\\|", 2);
            if (parts.length == 2 && parts[0].trim().matches("\\d{1,18}")) {
                String text = parts[1].trim();
                lines.put(Long.parseLong(parts[0].trim()),
                        text.substring(0, Math.min(300, text.length())));
            }
        }
        return lines;
    }

    private String result(Ball b) {
        if (b.wicket) return "wicket";
        if (b.extra != null) return b.extra + ", 1 extra run";
        return b.runs + " runs";
    }

    private String template(Ball b) {
        return b.bowler + " to " + b.striker + ": " + result(b) + ".";
    }
}
