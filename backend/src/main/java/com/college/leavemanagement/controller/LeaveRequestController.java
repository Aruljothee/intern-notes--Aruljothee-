
package com.college.leavemanagement.controller;

import java.util.List;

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
import org.springframework.web.server.ResponseStatusException;

import com.college.leavemanagement.dto.AdminLeaveRequestResponse;
import com.college.leavemanagement.dto.LeaveRequestCreateRequest;
import com.college.leavemanagement.dto.LeaveRequestCreatedResponse;
import com.college.leavemanagement.dto.LeaveRequestResponse;
import com.college.leavemanagement.dto.LeaveStatusUpdateRequest;
import com.college.leavemanagement.dto.StatusUpdateResponse;
import com.college.leavemanagement.entity.AppUser;
import com.college.leavemanagement.entity.LeaveRequest;
import com.college.leavemanagement.service.LeaveRequestService;
import com.college.leavemanagement.service.StudentProvisioningService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/leaves")
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;
    private final StudentProvisioningService provisioningService;

    public LeaveRequestController(
            LeaveRequestService leaveRequestService,
            StudentProvisioningService provisioningService) {
        this.leaveRequestService = leaveRequestService;
        this.provisioningService = provisioningService;
    }

    // 1. Submit leave request
    @PostMapping
    public ResponseEntity<LeaveRequestCreatedResponse> submitLeaveRequest(
            @Valid @RequestBody LeaveRequestCreateRequest request,
            Authentication authentication) {

        AppUser student = authenticatedStudent(authentication);

        LeaveRequest saved = leaveRequestService.submitLeaveRequest(
                student,
                request.startDate(),
                request.endDate(),
                request.leaveType(),
                request.reason());

        LeaveRequestCreatedResponse response =
                new LeaveRequestCreatedResponse(
                        "Leave request submitted successfully",
                        saved.getId(),
                        saved.getLeaveType(),
                        saved.getStartDate().toString(),
                        saved.getEndDate().toString(),
                        saved.getReason(),
                        saved.getStatus());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. Get student leave requests
    @GetMapping
    public ResponseEntity<List<LeaveRequestResponse>>
            getStudentLeaveRequests(Authentication authentication) {

        AppUser student = authenticatedStudent(authentication);

        List<LeaveRequestResponse> result =
                leaveRequestService
                        .getStudentLeaveRequests(student.getId())
                        .stream()
                        .map(leave -> new LeaveRequestResponse(
                                leave.getId(),
                                leave.getLeaveType(),
                                leave.getStartDate(),
                                leave.getEndDate(),
                                leave.getReason(),
                                leave.getStatus()))
                        .toList();

        return ResponseEntity.ok(result);
    }

    // 3. Get all leave requests (Admin)
    @GetMapping("/admin")
    public ResponseEntity<List<AdminLeaveRequestResponse>>
            getAllLeaveRequests() {

        List<LeaveRequest> requests =
                leaveRequestService.getAllLeaveRequests();

        List<AdminLeaveRequestResponse> result =
                requests.stream()
                        .map(leave -> new AdminLeaveRequestResponse(
                                leave.getId(),
                                leave.getStudent().getEmail(),
                                leave.getLeaveType(),
                                leave.getStartDate(),
                                leave.getEndDate(),
                                leave.getReason(),
                                leave.getStatus()))
                        .toList();

        return ResponseEntity.ok(result);
    }

    // 4. Update leave status (Admin)
    @PutMapping("/{id}/status")
    public ResponseEntity<StatusUpdateResponse> updateLeaveStatus(
            @PathVariable Long id,
            @RequestBody LeaveStatusUpdateRequest request) {

        LeaveRequest updated =
                leaveRequestService.updateLeaveStatus(
                        id, request.status());

        StatusUpdateResponse response =
                new StatusUpdateResponse(
                        "Leave status updated successfully",
                        updated.getId(),
                        updated.getStatus());

        return ResponseEntity.ok(response);
    }

    // 5. Cancel own pending leave request (Student)
    @PutMapping("/{id}/cancel")
    public ResponseEntity<StatusUpdateResponse> cancelLeaveRequest(
            @PathVariable Long id,
            Authentication authentication) {

        AppUser student = authenticatedStudent(authentication);

        LeaveRequest cancelled =
                leaveRequestService.cancelStudentLeaveRequest(
                        id, student.getId());

        StatusUpdateResponse response =
                new StatusUpdateResponse(
                        "Leave request cancelled successfully",
                        cancelled.getId(),
                        cancelled.getStatus());

        return ResponseEntity.ok(response);
    }

    // 6. Authenticate and provision student
    private AppUser authenticatedStudent(
            Authentication authentication) {

        if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "A valid Keycloak access token is required");
        }

        return provisioningService.provisionStudent(
                jwtAuth.getToken());
    }
}
