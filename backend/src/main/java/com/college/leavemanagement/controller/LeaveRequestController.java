
package com.college.leavemanagement.controller;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.college.leavemanagement.entity.AppUser;
import com.college.leavemanagement.entity.LeaveRequest;
import com.college.leavemanagement.repository.AppUserRepository;
import com.college.leavemanagement.service.LeaveRequestService;

@RestController
@RequestMapping("/api/leaves")
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;
    private final AppUserRepository appUserRepository;

    public LeaveRequestController(
            LeaveRequestService leaveRequestService,
            AppUserRepository appUserRepository) {
        this.leaveRequestService = leaveRequestService;
        this.appUserRepository = appUserRepository;
    }

    private String authenticatedEmail(Authentication authentication) {
        if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
            throw new IllegalArgumentException(
                    "A valid Keycloak access token is required");
        }

        String email = jwtAuth.getToken().getClaimAsString("email");

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Your Keycloak account must have an email address");
        }

        return email.trim().toLowerCase();
    }

    private AppUser findStudent(String email) {
        AppUser student = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No matching student account exists in the database"));

        if (!"STUDENT".equalsIgnoreCase(student.getRole())) {
            throw new IllegalArgumentException(
                    "This account is not registered as a student");
        }

        return student;
    }

    @PostMapping
    public ResponseEntity<?> submitLeaveRequest(
            @RequestBody Map<String, String> request,
            Authentication authentication) {
        try {
            // The student email comes from Keycloak, not the request body.
            String email = authenticatedEmail(authentication);
            AppUser student = findStudent(email);

            String leaveType = request.get("leaveType");
            String startDateText = request.get("startDate");
            String endDateText = request.get("endDate");
            String reason = request.get("reason");

            if (leaveType == null || leaveType.isBlank()) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Leave type is required"));
            }

            if (startDateText == null || startDateText.isBlank()
                    || endDateText == null || endDateText.isBlank()) {
                return ResponseEntity.badRequest().body(
                        Map.of("error",
                                "Start date and end date are required"));
            }

            if (reason == null || reason.isBlank()) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Reason for leave is required"));
            }

            if (reason.trim().length() > 1000) {
                return ResponseEntity.badRequest().body(
                        Map.of("error",
                                "Reason must not exceed 1000 characters"));
            }

            LocalDate startDate = LocalDate.parse(startDateText);
            LocalDate endDate = LocalDate.parse(endDateText);

            if (endDate.isBefore(startDate)) {
                return ResponseEntity.badRequest().body(
                        Map.of("error",
                                "End date cannot be before the start date"));
            }

            LeaveRequest saved = leaveRequestService.submitLeaveRequest(
                    student, startDate, endDate,
                    leaveType.trim(), reason.trim());

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message", "Leave request submitted successfully",
                    "id", saved.getId(),
                    "leaveType", saved.getLeaveType(),
                    "startDate", saved.getStartDate().toString(),
                    "endDate", saved.getEndDate().toString(),
                    "reason", saved.getReason(),
                    "status", saved.getStatus()));

        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("error",
                            "Enter valid dates in yyyy-MM-dd format"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(
                    HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("error", "Unable to submit leave request"));
        }
    }

    @GetMapping
    public ResponseEntity<?> getStudentLeaveRequests(
            Authentication authentication) {
        try {
            String email = authenticatedEmail(authentication);
            AppUser student = findStudent(email);

            List<Map<String, Object>> result =
                    leaveRequestService
                            .getStudentLeaveRequests(student.getId())
                            .stream()
                            .map(leave -> Map.<String, Object>of(
                                    "id", leave.getId(),
                                    "leaveType", leave.getLeaveType(),
                                    "startDate",
                                    leave.getStartDate().toString(),
                                    "endDate",
                                    leave.getEndDate().toString(),
                                    "reason", leave.getReason(),
                                    "status", leave.getStatus()))
                            .toList();

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(
                    HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("error", "Unable to retrieve leave requests"));
        }
    }

    @GetMapping("/admin")
    public ResponseEntity<?> getAllLeaveRequests() {
        List<LeaveRequest> requests =
                leaveRequestService.getAllLeaveRequests();

        List<Map<String, Object>> result = requests.stream()
                .map(leave -> Map.<String, Object>of(
                        "id", leave.getId(),
                        "studentEmail", leave.getStudent().getEmail(),
                        "leaveType", leave.getLeaveType(),
                        "startDate", leave.getStartDate().toString(),
                        "endDate", leave.getEndDate().toString(),
                        "reason", leave.getReason(),
                        "status", leave.getStatus()))
                .toList();

        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateLeaveStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            LeaveRequest updated = leaveRequestService.updateLeaveStatus(
                    id, request.get("status"));

            return ResponseEntity.ok(Map.of(
                    "message", "Leave status updated successfully",
                    "id", updated.getId(),
                    "status", updated.getStatus()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(
                    HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("error", "Unable to update leave status"));
        }
    }
}
