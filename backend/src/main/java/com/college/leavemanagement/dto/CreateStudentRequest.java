package com.college.leavemanagement.dto;

public record CreateStudentRequest(
        String firstName,
        String lastName,
        String email,
        String password
) {
}