package com.disha.krikbuzz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.disha.krikbuzz.entity.Match;

public interface MatchRepository extends JpaRepository<Match, String> {
	
}