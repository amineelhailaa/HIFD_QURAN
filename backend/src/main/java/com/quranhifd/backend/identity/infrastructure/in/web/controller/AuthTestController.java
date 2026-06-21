package com.quranhifd.backend.identity.infrastructure.in.web.controller;

import java.util.Map;

import com.quranhifd.backend.identity.application.port.in.CurrentUserProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AuthTestController {

    private final CurrentUserProvider currentUserProvider;

    public AuthTestController(CurrentUserProvider currentUserProvider) {
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping("/public")
    public Map<String, String> publicEndpoint() {
        return Map.of("message", "Endpoint public: pas besoin de connexion.");
    }

    @GetMapping("/me")
    public Map<String, Object> me() {
        var user = currentUserProvider.currentUser();
        return Map.of("userId", user.id().toString(), "roles", user.roles());
    }

    @GetMapping("/student")
    public Map<String, String> studentEndpoint() {
        return Map.of("message", "Endpoint STUDENT: acces autorise.");
    }

    @GetMapping("/admin")
    public Map<String, String> adminEndpoint() {
        return Map.of("message", "Endpoint ADMIN: acces autorise.");
    }
}
