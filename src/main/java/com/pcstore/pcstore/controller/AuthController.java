package com.pcstore.pcstore.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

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
}