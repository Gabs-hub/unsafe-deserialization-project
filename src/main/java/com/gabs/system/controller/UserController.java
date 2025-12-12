package com.gabs.system.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import com.gabs.system.dto.UserRequest;
import com.gabs.system.model.SessionUser;
import com.gabs.system.model.User;
import com.gabs.system.service.UserService;

import jakarta.validation.Valid;

import java.util.Base64;
import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    private boolean isAdmin(String token) throws Exception {
        byte[] decoded = Base64.getDecoder().decode(token);
        SessionUser sessionUser = service.deserialize(decoded);
        return "ADMIN".equals(sessionUser.getRole());
    }

    @GetMapping
    public ResponseEntity<?> all(@RequestHeader("X-User-Token") String token) {
        try {
            if (!isAdmin(token)) {
                return ResponseEntity.status(403).body("Forbidden: Admins only");
            }
            List<User> users = service.findAll();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid token: " + e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> create(
            @RequestHeader("X-User-Token") String token,
            @Valid 
            @RequestBody UserRequest request) {

        try {
            if (!isAdmin(token)) {
                return ResponseEntity.status(403).body("Forbidden: Admins only");
            }

            User created = service.create(request);
            return ResponseEntity.ok(created);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid token: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @RequestHeader("X-User-Token") String token,
            @PathVariable String id,
            @Valid
            @RequestBody UserRequest request) {

        try {
            if (!isAdmin(token)) {
                return ResponseEntity.status(403).body("Forbidden: Admins only");
            }

            User updated = service.update(id, request);
            return ResponseEntity.ok(updated);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid token: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @RequestHeader("X-User-Token") String token,
            @PathVariable String id) {

        try {
            if (!isAdmin(token)) {
                return ResponseEntity.status(403).body("Forbidden: Admins only");
            }

            service.delete(id);
            return ResponseEntity.ok("User deleted");

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid token: " + e.getMessage());
        }
    }

    @GetMapping("/admin-only")
    public ResponseEntity<String> adminOnly(
            @RequestHeader("X-User-Token") String token) {

        try {
            if (!isAdmin(token)) {
                return ResponseEntity.status(403).body("Forbidden: Admins only");
            }
            return ResponseEntity.ok("Welcome admin");

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid token: " + e.getMessage());
        }
    }
}
