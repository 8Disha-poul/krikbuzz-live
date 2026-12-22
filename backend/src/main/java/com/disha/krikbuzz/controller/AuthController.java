package com.disha.krikbuzz.controller;

import java.util.Map;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import com.disha.krikbuzz.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    record SignupRequest(@NotBlank @Email String email,
                         @NotBlank @Size(min = 6, max = 72) String password,
                         @NotBlank String name) {}

    record LoginRequest(@NotBlank String email, @NotBlank String password) {}

    @PostMapping("/signup")
    public Map<String, Object> signup(@Valid @RequestBody SignupRequest r) {
        return auth.signup(r.email(), r.password(), r.name());
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginRequest r) {
        return auth.login(r.email(), r.password());
    }
}
