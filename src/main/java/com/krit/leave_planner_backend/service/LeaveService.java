package com.krit.leave_planner_backend.service;

import com.krit.leave_planner_backend.dto.LeaveResponse;
import com.krit.leave_planner_backend.entity.Holiday;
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
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class LeaveService {

    private static final int MAX_RANGE_DAYS = 92;   // about three months; stops a typo from filling years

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
    public List<LeaveResponse> setLeave(Integer userId, LocalDate startDate, LocalDate endDate, LeaveType type) {
        checkCanEdit(userId);
        checkRange(startDate, endDate);
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User " + userId + " not found");
        }

        List<LocalDate> workingDays = workingDays(startDate, endDate);
        if (workingDays.isEmpty()) {
            throw new InvalidLeaveException("There is no working day in this range");
        }

        // One query for the whole range, then change the days that exist and add the ones that don't
        Map<LocalDate, Leave> existing = leaveRepository
                .findByUserIdAndLeaveDateBetween(userId, startDate, endDate).stream()
                .collect(Collectors.toMap(Leave::getLeaveDate, Function.identity()));

        List<Leave> leaves = workingDays.stream()
                .map(date -> {
                    Leave leave = existing.getOrDefault(date, new Leave());
                    leave.setUserId(userId);
                    leave.setLeaveDate(date);
                    leave.setType(type);
                    return leave;
                })
                .toList();

        return leaveRepository.saveAll(leaves).stream()
                .map(LeaveResponse::from)
                .toList();
    }

    /** Removing leave that isn't there is fine: the result is the same. */
    @Transactional
    public void removeLeave(Integer userId, LocalDate startDate, LocalDate endDate) {
        checkCanEdit(userId);
        checkRange(startDate, endDate);
        leaveRepository.deleteAll(leaveRepository.findByUserIdAndLeaveDateBetween(userId, startDate, endDate));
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

    private void checkRange(LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new InvalidLeaveException("End date must not be before start date");
        }
        if (ChronoUnit.DAYS.between(startDate, endDate) >= MAX_RANGE_DAYS) {
            throw new InvalidLeaveException("Leave can be at most " + MAX_RANGE_DAYS + " days at a time");
        }
    }

    /** The days in the range without weekends and holidays. */
    private List<LocalDate> workingDays(LocalDate startDate, LocalDate endDate) {
        Set<LocalDate> holidays = holidayRepository.findByDateBetweenOrderByDate(startDate, endDate).stream()
                .map(Holiday::getDate)
                .collect(Collectors.toSet());

        return startDate.datesUntil(endDate.plusDays(1))
                .filter(date -> date.getDayOfWeek() != DayOfWeek.SATURDAY && date.getDayOfWeek() != DayOfWeek.SUNDAY)
                .filter(date -> !holidays.contains(date))
                .toList();
    }
}
