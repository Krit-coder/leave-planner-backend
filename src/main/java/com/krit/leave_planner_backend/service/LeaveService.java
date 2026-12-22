package com.krit.leave_planner_backend.service;

import com.krit.leave_planner_backend.dto.LeaveResponse;
import com.krit.leave_planner_backend.entity.Leave;
import com.krit.leave_planner_backend.entity.LeaveType;
import com.krit.leave_planner_backend.exception.InvalidLeaveException;
import com.krit.leave_planner_backend.exception.ResourceNotFoundException;
import com.krit.leave_planner_backend.repository.HolidayRepository;
import com.krit.leave_planner_backend.repository.LeaveRepository;
import com.krit.leave_planner_backend.repository.UserRepository;
import com.krit.leave_planner_backend.security.UserPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Service
public class LeaveService {

    private final LeaveRepository leaveRepository;
    private final UserRepository userRepository;
    private final HolidayRepository holidayRepository;

    public LeaveService(LeaveRepository leaveRepository,
                        UserRepository userRepository,
                        HolidayRepository holidayRepository) {
        this.leaveRepository = leaveRepository;
        this.userRepository = userRepository;
        this.holidayRepository = holidayRepository;
    }

    @Transactional(readOnly = true)
    public List<LeaveResponse> getLeaves(LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new InvalidLeaveException("End date must not be before start date");
        }
        return leaveRepository.findByLeaveDateBetweenOrderByLeaveDate(startDate, endDate).stream()
                .map(LeaveResponse::from)
                .toList();
    }

    @Transactional
    public LeaveResponse setLeave(Integer userId, LocalDate date, LeaveType type) {
        checkCanEdit(userId);
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User " + userId + " not found");
        }
        checkWorkingDay(date);

        Leave leave = leaveRepository.findByUserIdAndLeaveDate(userId, date)
                .orElseGet(() -> {
                    Leave created = new Leave();
                    created.setUserId(userId);
                    created.setLeaveDate(date);
                    return created;
                });
        leave.setType(type);
        return LeaveResponse.from(leaveRepository.save(leave));
    }

    /** Removing a leave that isn't there is fine: the result is the same. */
    @Transactional
    public void removeLeave(Integer userId, LocalDate date) {
        checkCanEdit(userId);
        leaveRepository.findByUserIdAndLeaveDate(userId, date)
                .ifPresent(leaveRepository::delete);
    }

    /** Managers can edit anyone; everyone else only their own calendar. */
    private void checkCanEdit(Integer userId) {
        UserPrincipal currentUser = (UserPrincipal) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        if (!currentUser.isManager() && !currentUser.getUserId().equals(userId)) {
            throw new AccessDeniedException("You can only edit your own calendar");
        }
    }

    private void checkWorkingDay(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            throw new InvalidLeaveException("Leave can't be added on a weekend");
        }
        if (holidayRepository.existsById(date)) {
            throw new InvalidLeaveException("Leave can't be added on a holiday");
        }
    }
}
