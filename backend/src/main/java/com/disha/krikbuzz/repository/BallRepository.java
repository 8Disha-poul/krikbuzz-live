package com.disha.krikbuzz.repository;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.disha.krikbuzz.entity.Ball;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface BallRepository extends JpaRepository<Ball, Long> {
    Optional<Ball> findTopByMatchIdOrderBySeqDesc(String matchId);
    List<Ball> findByMatchIdAndSeqGreaterThanOrderBySeq(String matchId, long seq);
    List<Ball> findByMatchIdAndMatchNoAndInningsAndOverNo(String matchId, int matchNo, int innings, int overNo);
    List<Ball> findByMatchIdAndMatchNoOrderBySeq(String matchId, int matchNo);
    @Transactional
    @Modifying
    @Query("delete from Ball b where b.matchId = ?1 and b.seq < ?2")
    void deleteOld(String matchId, long seq);
}