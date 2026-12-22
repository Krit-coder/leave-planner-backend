package com.krit.leave_planner_backend.dto;

import com.krit.leave_planner_backend.entity.Leave;
import com.krit.leave_planner_backend.entity.LeaveType;

import java.time.LocalDate;

public record LeaveResponse(Integer userId, LocalDate leaveDate, LeaveType type) {

    public static LeaveResponse from(Leave leave) {
        return new LeaveResponse(leave.getUserId(), leave.getLeaveDate(), leave.getType());
    }
}
