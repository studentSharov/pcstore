// src/main/java/com/pcstore/pcstore/controller/AuthController.java
package com.pcstore.pcstore.controller;

import com.pcstore.pcstore.controller.dto.RegisterRequest;
import com.pcstore.pcstore.entity.AppUser;
import com.pcstore.pcstore.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;

    public AuthController(UserRepository userRepository, PasswordEncoder encoder) {
        this.userRepository = userRepository;
        this.encoder = encoder;
    }

    @GetMapping("/me")
    public Map<String, Object> me(Authentication auth) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (auth == null) {
            result.put("authenticated", false);
            return result;
        }

        result.put("authenticated", auth.isAuthenticated());
        result.put("username", auth.getName());
        result.put("roles", auth.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .collect(Collectors.toList()));
        return result;
    }

    // Регистрация (создаёт USER)
    @PostMapping("/register")
    public Map<String, Object> register(@Valid @RequestBody RegisterRequest req) {
        if (userRepository.existsByUsernameIgnoreCase(req.getUsername())) {
            throw new IllegalArgumentException("Username already taken: " + req.getUsername());
        }

        AppUser u = new AppUser();
        u.setUsername(req.getUsername());
        u.setPasswordHash(encoder.encode(req.getPassword()));
        u.setRole("USER");
        u.setEnabled(true);

        AppUser saved = userRepository.save(u);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", saved.getId());
        result.put("username", saved.getUsername());
        result.put("role", saved.getRole());
        result.put("enabled", saved.isEnabled());
        return result;
    }
}
