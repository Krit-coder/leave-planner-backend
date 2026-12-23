package com.krit.leave_planner_backend.dto;

import com.krit.leave_planner_backend.entity.LeaveType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/** One leave from the first to the last day. For a single day, both dates are the same. */
public record LeaveRequest(
        @NotNull Integer userId,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @NotNull LeaveType type
) {
}
