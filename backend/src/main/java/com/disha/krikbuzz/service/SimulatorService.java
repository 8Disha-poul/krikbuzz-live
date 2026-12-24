package com.disha.krikbuzz.service;

import java.util.Random;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.disha.krikbuzz.entity.Ball;
import com.disha.krikbuzz.repository.BallRepository;

@Service
public class SimulatorService {
    private final BallRepository balls;
    private final BallHub hub;
    private ScoringService scoring;
    private final Random random = new Random();
    private final String[] teamA = {"Arjun","Rohan","Vikram","Sameer","Nikhil","Karan","Ajay","Imran","Deepak","Manoj","Suresh"};
    private final String[] teamB = {"Rahul","Aditya","Pranav","Yash","Omkar","Sagar","Tejas","Irfan","Ganesh","Vishal","Amit"};

    public SimulatorService(BallRepository balls, BallHub hub, ScoringService scoring) {
        this.balls = balls;
        this.hub = hub;
        this.scoring=scoring;
    }

    @Scheduled(fixedRate = 2500)
    public void autoBall() {
        nextBall("demo");
    }

    // synchronized: two calls must not create the same seq
    public synchronized Ball nextBall(String matchId) {
        Ball last = balls.findTopByMatchIdOrderBySeqDesc(matchId).orElse(null);
        Ball b = new Ball();
        b.matchId = matchId;
        b.seq = last == null ? 1 : last.seq + 1;

        boolean over = last != null && last.endsInnings();
        boolean newInnings = last == null || over;

        if (newInnings) {
            boolean second = last != null && last.innings == 1;
            b.innings = second ? 2 : 1;
            b.matchNo = last == null ? 1 : (second ? last.matchNo : last.matchNo + 1);
            b.target = second ? last.totalRuns + 1 : 0;
        } else {
            b.innings = last.innings;
            b.matchNo = last.matchNo;
            b.target = last.target;
            b.totalRuns = last.totalRuns;
            b.totalWickets = last.totalWickets;
            b.legalBalls = last.legalBalls;
        }

        String[] batting = b.innings == 1 ? teamA : teamB;
        String[] bowling = b.innings == 1 ? teamB : teamA;

        if (newInnings) {
            b.striker = batting[0];
            b.nonStriker = batting[1];
        } else {
            b.striker = last.wicket ? batting[last.totalWickets + 1] : last.striker;
            b.nonStriker = last.nonStriker;
            boolean oddRuns = last.extra == null && last.runs % 2 == 1;
            boolean overEnded = last.extra == null && last.legalBalls % 6 == 0;
            if (oddRuns != overEnded) { // swap strike
                String temp = b.striker;
                b.striker = b.nonStriker;
                b.nonStriker = temp;
            }
        }

        b.overNo = b.legalBalls / 6 + 1;
        b.ballNo = b.legalBalls % 6 + 1;
        b.bowler = bowling[10 - (b.overNo - 1) % 5];

        int chance = random.nextInt(100);
        if (chance < 5) {
            b.wicket = true;
            b.totalWickets++;
        } else if (chance < 11) {
            b.extra = chance < 9 ? "wide" : "noball";
            b.runs = 1;
        } else {
            int[] options = {0, 0, 0, 1, 1, 1, 1, 2, 4, 6};
            b.runs = options[random.nextInt(options.length)];
        }
        b.totalRuns += b.runs;
        if (b.extra == null) b.legalBalls++;

        Ball saved = balls.save(b);
        hub.broadcast(saved);
        scoring.scoreIfOverDone(saved);
        return saved;
    }
}
