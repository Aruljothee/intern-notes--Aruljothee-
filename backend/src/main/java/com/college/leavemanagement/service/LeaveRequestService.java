
package com.college.leavemanagement.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.college.leavemanagement.entity.AppUser;
import com.college.leavemanagement.entity.LeaveRequest;
import com.college.leavemanagement.repository.LeaveRequestRepository;

@Service
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;

    public LeaveRequestService(
            LeaveRequestRepository leaveRequestRepository) {
        this.leaveRequestRepository = leaveRequestRepository;
    }

    @Transactional
    public LeaveRequest submitLeaveRequest(
            AppUser student,
            LocalDate startDate,
            LocalDate endDate,
            String leaveType,
            String reason) {

        if (student == null) {
            throw new IllegalArgumentException(
                    "Student is required");
        }

        if (leaveType == null || leaveType.isBlank()) {
            throw new IllegalArgumentException(
                    "Leave type is required");
        }

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Start and end dates are required");
        }

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date");
        }

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException(
                    "Leave reason is required");
        }

        if (reason.length() > 500) {
            throw new IllegalArgumentException(
                    "Leave reason must not exceed 500 characters");
        }

        LeaveRequest request = new LeaveRequest();
        request.setLeaveType(leaveType.trim());
        request.setStartDate(startDate);
        request.setEndDate(endDate);
        request.setReason(reason.trim());
        request.setStatus("PENDING");
        request.setStudent(student);

        return leaveRequestRepository.save(request);
    }

    @Transactional(readOnly = true)
    public List<LeaveRequest> getStudentLeaveRequests(Long studentId) {
        return leaveRequestRepository.findByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public List<LeaveRequest> getAllLeaveRequests() {
        return leaveRequestRepository.findAll();
    }

    @Transactional
    public LeaveRequest updateLeaveStatus(Long requestId, String status) {

        if (requestId == null) {
            throw new IllegalArgumentException(
                    "Leave request ID is required");
        }

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException(
                    "Status is required");
        }

        String normalizedStatus = status.trim().toUpperCase();

        if (!normalizedStatus.equals("APPROVED")
                && !normalizedStatus.equals("REJECTED")) {
            throw new IllegalArgumentException(
                    "Status must be APPROVED or REJECTED");
        }

        LeaveRequest request = leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Leave request not found"));

        request.setStatus(normalizedStatus);

        return leaveRequestRepository.save(request);
    }

    // Cancel a student's own pending leave request
    @Transactional
    public LeaveRequest cancelStudentLeaveRequest(
            Long requestId,
            Long studentId) {

        if (requestId == null || studentId == null) {
            throw new IllegalArgumentException(
                    "Leave request ID and student ID are required");
        }

        LeaveRequest request = leaveRequestRepository
                .findByIdAndStudentId(requestId, studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Leave request not found"));

        if (!"PENDING".equalsIgnoreCase(request.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only pending leave requests can be cancelled");
        }

        request.setStatus("CANCELLED");

        return leaveRequestRepository.save(request);
    }
}
