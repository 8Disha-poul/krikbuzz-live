package com.disha.krikbuzz.service;

import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.disha.krikbuzz.entity.*;
import com.disha.krikbuzz.repository.*;

@Service
public class AuthService {
    private final UserRepository users;
    private final AuthTokenRepository tokens;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository users, AuthTokenRepository tokens) {
        this.users = users;
        this.tokens = tokens;
    }

    public Map<String, Object> signup(String email, String password, String name) {
        email = email.toLowerCase();
        if (users.findByEmail(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        User user = users.save(new User(email, name, encoder.encode(password), "fan"));
        return response(user);
    }

    public Map<String, Object> login(String email, String password) {
        User user = users.findByEmail(email.toLowerCase()).orElse(null);
        if (user == null || !encoder.matches(password, user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password");
        }
        return response(user);
    }

    // header looks like "Bearer <token>"
    public User requireUser(String header) {
        if (header != null && header.startsWith("Bearer ")) {
            AuthToken t = tokens.findById(header.substring(7)).orElse(null);
            if (t != null) return t.getUser();
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in");
    }

    private Map<String, Object> response(User user) {
        String token = UUID.randomUUID().toString();
        tokens.save(new AuthToken(token, user));
        return Map.of("token", token, "user", Map.of(
                "id", user.getId(), "email", user.getEmail(),
                "name", user.getName(), "role", user.getRole()));
    }
}