package com.disha.krikbuzz.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.disha.krikbuzz.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}