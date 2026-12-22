package com.krit.leave_planner_backend.exception;

public class InvalidLeaveException extends RuntimeException {

    public InvalidLeaveException(String message) {
        super(message);
    }
}
