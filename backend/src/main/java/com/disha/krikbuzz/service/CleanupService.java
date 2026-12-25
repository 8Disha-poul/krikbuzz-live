package com.disha.krikbuzz.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.disha.krikbuzz.repository.BallRepository;

@Service
public class CleanupService {
    private final BallRepository balls;

    public CleanupService(BallRepository balls) {
        this.balls = balls;
    }

    @Scheduled(fixedDelay = 3600000) // every hour
    public void removeOldBalls() {
        balls.findTopByMatchIdOrderBySeqDesc("demo")
             .ifPresent(last -> balls.deleteOld("demo", last.seq - 20000));
    }
}
