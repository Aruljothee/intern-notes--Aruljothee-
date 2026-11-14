
package com.college.leavemanagement.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.college.leavemanagement.entity.AppUser;
import com.college.leavemanagement.service.AppUserService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final AppUserService appUserService;

    public AuthController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    // Register a student account
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String password = request.get("password");

            AppUser user = appUserService.registerUser(
                    email, password, "STUDENT");

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message", "Account created successfully",
                    "email", user.getEmail(),
                    "role", user.getRole()
            ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", e.getMessage()));
        }
    }

    // Log in an existing student or admin
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String password = request.get("password");
            String role = request.get("role");

            if (email == null || email.isBlank()
                    || password == null || password.isBlank()
                    || role == null || role.isBlank()) {
                return ResponseEntity.badRequest().body(
                        Map.of("error",
                                "Email, password, and role are required"));
            }

            if (!role.equalsIgnoreCase("STUDENT")
                    && !role.equalsIgnoreCase("ADMIN")) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Invalid account role"));
            }

            AppUser user = appUserService.loginUser(
                    email, password, role);

            return ResponseEntity.ok(Map.of(
                    "message", "Login successful",
                    "email", user.getEmail(),
                    "role", user.getRole()
            ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", e.getMessage()));
        }
    }
}
