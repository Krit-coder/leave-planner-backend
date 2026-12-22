package com.krit.leave_planner_backend.dto;

import com.krit.leave_planner_backend.entity.LeaveType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record LeaveRequest(
        @NotNull Integer userId,
        @NotNull LocalDate date,
        @NotNull LeaveType type
) {
}
