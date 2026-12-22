package com.disha.krikbuzz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.disha.krikbuzz.entity.AuthToken;

public interface AuthTokenRepository extends JpaRepository<AuthToken, String> {
}
