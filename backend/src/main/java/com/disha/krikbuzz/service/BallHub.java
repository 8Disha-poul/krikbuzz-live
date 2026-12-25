package com.disha.krikbuzz.service;

import java.util.*;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.ObjectMapper;
import com.disha.krikbuzz.entity.Ball;
import com.disha.krikbuzz.entity.ChatMessage;
import com.disha.krikbuzz.repository.BallRepository;

@Component
public class BallHub extends TextWebSocketHandler {

    static class Fan {
        String matchId;
        long lastSeq;
    }

    private final Map<WebSocketSession, Fan> fans = new HashMap<>();
    private final BallRepository balls;
    private final ObjectMapper mapper;

    public BallHub(BallRepository balls, ObjectMapper mapper) {
        this.balls = balls;
        this.mapper = mapper;
    }

    // synchronized: no live ball can slip in while we send the missed ones
    @Override
    public synchronized void afterConnectionEstablished(WebSocketSession session) {
        var params = UriComponentsBuilder.fromUri(session.getUri()).build().getQueryParams();
        Fan fan = new Fan();
        fan.matchId = params.getFirst("matchId");
        fans.put(session, fan);

        String since = params.getFirst("since");
        if (since != null) {
            for (Ball b : balls.findByMatchIdAndSeqGreaterThanOrderBySeq(fan.matchId, Long.parseLong(since))) {
                send(session, fan, b);
            }
        }
    }

    public synchronized void broadcast(Ball ball) {
        for (var entry : new ArrayList<>(fans.entrySet())) {
            if (ball.matchId.equals(entry.getValue().matchId)) {
                send(entry.getKey(), entry.getValue(), ball);
            }
        }
    }

    private void send(WebSocketSession session, Fan fan, Ball ball) {
        if (ball.seq <= fan.lastSeq) return; // already sent
        try {
            session.sendMessage(new TextMessage(mapper.writeValueAsString(ball)));
            fan.lastSeq = ball.seq;
        } catch (Exception e) {
            fans.remove(session);
        }
    }

    @Override
    public synchronized void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        fans.remove(session);
    }
    public synchronized void sendToMatch(String matchId, Object data) {
        TextMessage json = new TextMessage(mapper.writeValueAsString(data));
        for (var entry : new ArrayList<>(fans.entrySet())) {
            if (matchId.equals(entry.getValue().matchId)) {
                try { entry.getKey().sendMessage(json); }
                catch (Exception e) { fans.remove(entry.getKey()); }
            }
        }
    }

    public synchronized boolean hasFans(String matchId) {
        return fans.values().stream().anyMatch(f -> matchId.equals(f.matchId));
    }
}
