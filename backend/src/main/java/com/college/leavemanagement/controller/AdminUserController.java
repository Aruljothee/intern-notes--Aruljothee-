package com.college.leavemanagement.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.college.leavemanagement.dto.CreateStudentRequest;
import com.college.leavemanagement.dto.CreateStudentResponse;
import com.college.leavemanagement.service.KeycloakUserService;

@RestController
@RequestMapping("/api/admin/users")
@CrossOrigin(origins = "http://localhost:5173")
public class AdminUserController {

    private final KeycloakUserService keycloakUserService;

    public AdminUserController(KeycloakUserService keycloakUserService) {
        this.keycloakUserService = keycloakUserService;
    }

    @PostMapping
    public ResponseEntity<CreateStudentResponse> createStudent(
            @RequestBody CreateStudentRequest request) {

        if (request.firstName() == null || request.firstName().isBlank()
                || request.lastName() == null || request.lastName().isBlank()
                || request.email() == null || request.email().isBlank()
                || request.password() == null || request.password().isBlank()) {

            throw new IllegalArgumentException(
                    "First name, last name, email and password are required");
        }

        String userId = keycloakUserService.createStudent(
                request.firstName(),
                request.lastName(),
                request.email(),
                request.password()
        );

        CreateStudentResponse response = new CreateStudentResponse(
                "Student created successfully",
                userId,
                request.email(),
                "STUDENT"
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}