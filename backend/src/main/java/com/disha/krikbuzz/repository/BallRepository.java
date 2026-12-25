package com.disha.krikbuzz.repository;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.disha.krikbuzz.entity.Ball;

public interface BallRepository extends JpaRepository<Ball, Long> {
    Optional<Ball> findTopByMatchIdOrderBySeqDesc(String matchId);
    List<Ball> findByMatchIdAndSeqGreaterThanOrderBySeq(String matchId, long seq);
    List<Ball> findByMatchIdAndMatchNoAndInningsAndOverNo(String matchId, int matchNo, int innings, int overNo);
    List<Ball> findByMatchIdAndMatchNoOrderBySeq(String matchId, int matchNo);
}