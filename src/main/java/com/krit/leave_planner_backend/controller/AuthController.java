package com.krit.leave_planner_backend.controller;

import com.krit.leave_planner_backend.dto.LoginRequest;
import com.krit.leave_planner_backend.dto.LoginResponse;
import com.krit.leave_planner_backend.entity.User;
import com.krit.leave_planner_backend.service.JwtService;
import com.krit.leave_planner_backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;
    private final PasswordEncoder encoder;

    public AuthController(UserService userService, JwtService jwtService, PasswordEncoder encoder) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.encoder = encoder;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {

        // Same message for both cases, so nobody can find out which emails exist
        User user = userService.findByEmail(request.email())
                .filter(u -> encoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        return new LoginResponse(
                jwtService.generateToken(user),
                user.getId(),
                user.getName(),
                user.getRole(),
                user.isManager() ? 1 : 0
        );
    }
}
