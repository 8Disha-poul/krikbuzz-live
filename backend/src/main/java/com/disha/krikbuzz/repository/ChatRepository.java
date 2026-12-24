package com.disha.krikbuzz.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.disha.krikbuzz.entity.ChatMessage;

public interface ChatRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findTop20ByMatchIdOrderByIdDesc(String matchId);
}