package com.krit.leave_planner_backend.dto;

import com.krit.leave_planner_backend.entity.User;

/** What the public user list may show. Never the password hash, email or employee id. */
public record UserResponse(Integer id, String name, String role, String location, String module) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(), user.getName(), user.getRole(), user.getLocation(), user.getModule());
    }
}
