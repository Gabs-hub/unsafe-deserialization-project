package com.gabs.system.service;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.gabs.system.dto.LoginRequest;
import com.gabs.system.model.SessionUser;
import com.gabs.system.model.User;

import java.util.Base64;

@Service
public class AuthService {

    private final UserService userService;

    public AuthService(UserService userService) {
        this.userService = userService;
    }

    public ResponseEntity<String> login(LoginRequest loginRequest) {

        return userService.findByUsername(loginRequest.getUsername())
                .filter(u -> u.getPassword().equals(loginRequest.getPassword()))
                .map(u -> generateTokenResponse(u))
                .orElse(ResponseEntity.status(401).body("Invalid credentials"));
    }

    private ResponseEntity<String> generateTokenResponse(User u) {
        try {
            SessionUser sessionUser = new SessionUser(u.getUsername(), u.getRole());
            byte[] serialized = userService.serialize(sessionUser);

            String token = Base64.getEncoder().encodeToString(serialized);

            String response = token + "|" + u.getRole();

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }
}
