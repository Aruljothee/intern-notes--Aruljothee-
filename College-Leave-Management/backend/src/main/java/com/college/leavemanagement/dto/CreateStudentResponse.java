package com.college.leavemanagement.dto;

public record CreateStudentResponse(
        String message,
        String userId,
        String email,
        String role
) {
}