package com.krit.leave_planner_backend.controller;

import com.krit.leave_planner_backend.dto.LeaveRequest;
import com.krit.leave_planner_backend.dto.LeaveResponse;
import com.krit.leave_planner_backend.service.LeaveService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @GetMapping
    public List<LeaveResponse> getLeaves(
            @RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate endDate) {

        return leaveService.getLeaves(startDate, endDate);
    }

    /**
     * Sets the leave of one person for every working day in the range, and returns the days that were saved.
     * All days are saved together or not at all. Safe to retry.
     */
    @PutMapping
    public List<LeaveResponse> setLeave(@Valid @RequestBody LeaveRequest request) {
        return leaveService.setLeave(request.userId(), request.startDate(), request.endDate(), request.type());
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeLeave(
            @RequestParam Integer userId,
            @RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate endDate) {

        leaveService.removeLeave(userId, startDate, endDate);
    }
}
