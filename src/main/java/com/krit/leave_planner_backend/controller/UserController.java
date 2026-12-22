package com.krit.leave_planner_backend.controller;

import com.krit.leave_planner_backend.dto.UserResponse;
import com.krit.leave_planner_backend.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping
    public List<UserResponse> getUsers() {
        return service.getAllUsers().stream()
                .map(UserResponse::from)
                .toList();
    }
}
