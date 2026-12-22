package com.krit.leave_planner_backend.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** The short code is what the API and the database use. */
public enum LeaveType {

    PLANNED("P"),
    UNPLANNED("U"),
    FIRST_HALF("1HF"),
    SECOND_HALF("2HF");

    private final String code;

    LeaveType(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

    @JsonCreator
    public static LeaveType fromCode(String code) {
        for (LeaveType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown leave type: " + code);
    }
}
