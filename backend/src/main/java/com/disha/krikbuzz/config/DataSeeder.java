package com.disha.krikbuzz.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import com.disha.krikbuzz.entity.*;
import com.disha.krikbuzz.repository.*;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final MatchRepository matches;
    @Value("${admin.password}")
    private String adminPassword;

    public DataSeeder(UserRepository users, MatchRepository matches) {
        this.users = users;
        this.matches = matches;
    }

    @Override
    public void run(String... args) {
        if (users.findByEmail("admin@krikbuzz.com").isEmpty()) {
            users.save(new User("admin@krikbuzz.com", "Admin",
                    new BCryptPasswordEncoder().encode(adminPassword), "admin"));
        }
        Match m = new Match();
        m.id = "demo";
        m.teamA = "Pune Panthers";
        m.teamB = "Solapur Strikers";
        matches.save(m);
    }
}
