package com.krit.leave_planner_backend.dto;

import com.krit.leave_planner_backend.entity.Holiday;

import java.time.LocalDate;

public record HolidayResponse(LocalDate date, String name) {

    public static HolidayResponse from(Holiday holiday) {
        return new HolidayResponse(holiday.getDate(), holiday.getName());
    }
}
