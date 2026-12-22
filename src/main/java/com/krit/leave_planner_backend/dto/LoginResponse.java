package com.krit.leave_planner_backend.dto;

public record LoginResponse(String token, Integer userId, String name, String role, Integer managerAccess) {
}
