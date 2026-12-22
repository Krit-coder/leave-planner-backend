package com.krit.leave_planner_backend.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Stores LeaveType as its short code, because "1HF" can't be an enum constant name. */
@Converter(autoApply = true)
public class LeaveTypeConverter implements AttributeConverter<LeaveType, String> {

    @Override
    public String convertToDatabaseColumn(LeaveType type) {
        return type == null ? null : type.getCode();
    }

    @Override
    public LeaveType convertToEntityAttribute(String code) {
        return code == null ? null : LeaveType.fromCode(code);
    }
}
