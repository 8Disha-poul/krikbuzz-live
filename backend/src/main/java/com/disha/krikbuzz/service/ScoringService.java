package com.disha.krikbuzz.service;

import java.util.List;
import org.springframework.stereotype.Service;
import com.disha.krikbuzz.entity.*;
import com.disha.krikbuzz.repository.*;

@Service
public class ScoringService {
    private final BallRepository balls;
    private final PredictionRepository predictions;

    public ScoringService(BallRepository balls, PredictionRepository predictions) {
        this.balls = balls;
        this.predictions = predictions;
    }

    public void scoreIfOverDone(Ball b) {
        boolean overDone = b.extra == null && b.legalBalls % 6 == 0;
        if (!overDone && !b.endsInnings()) return;

        int runs = balls.findByMatchIdAndMatchNoAndInningsAndOverNo(b.matchId, b.matchNo, b.innings, b.overNo)
                .stream().mapToInt(x -> x.runs).sum();
        int actual = runs <= 5 ? 0 : runs <= 10 ? 1 : 2;

        List<Prediction> list = predictions.findByMatchIdAndMatchNoAndInningsAndOverNo(
                b.matchId, b.matchNo, b.innings, b.overNo);
        for (Prediction p : list) {
            int guess = List.of("0-5", "6-10", "11+").indexOf(p.bucket);
            int gap = Math.abs(guess - actual);
            p.points = gap == 0 ? 10 : gap == 1 ? 3 : 0;
        }
        predictions.saveAll(list);
    }
}