package com.disha.krikbuzz.repository;

import java.util.List;
import org.springframework.data.jpa.repository.*;
import com.disha.krikbuzz.entity.Prediction;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {
    boolean existsByUserIdAndMatchIdAndMatchNoAndInningsAndOverNo(
            Long userId, String matchId, int matchNo, int innings, int overNo);

    List<Prediction> findByMatchIdAndMatchNoAndInningsAndOverNo(
            String matchId, int matchNo, int innings, int overNo);

    @Query("select p.userName, sum(p.points) from Prediction p where p.matchId = ?1 "
         + "group by p.userId, p.userName order by sum(p.points) desc")
    List<Object[]> leaderboard(String matchId);
}