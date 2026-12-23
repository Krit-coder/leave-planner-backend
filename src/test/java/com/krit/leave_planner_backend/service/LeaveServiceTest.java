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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeaveServiceTest {

    private static final LocalDate THURSDAY = LocalDate.of(2027, 1, 7);
    private static final LocalDate FRIDAY = THURSDAY.plusDays(1);
    private static final LocalDate NEXT_MONDAY = THURSDAY.plusDays(4);
    private static final LocalDate NEXT_TUESDAY = THURSDAY.plusDays(5);

    @Mock LeaveRepository leaveRepository;
    @Mock UserRepository userRepository;
    @Mock HolidayRepository holidayRepository;
    @InjectMocks LeaveService leaveService;

    @AfterEach
    void logOut() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void rangeSkipsWeekendsAndHolidays() {
        logInAs(2, false);
        when(userRepository.existsById(2)).thenReturn(true);
        List<Holiday> holidays = List.of(holiday(FRIDAY));
        when(holidayRepository.findByDateBetweenOrderByDate(THURSDAY, NEXT_TUESDAY)).thenReturn(holidays);
        when(leaveRepository.findByUserIdAndLeaveDateBetween(2, THURSDAY, NEXT_TUESDAY)).thenReturn(List.of());
        when(leaveRepository.saveAll(anyList())).thenAnswer(call -> call.getArgument(0));

        var saved = leaveService.setLeave(2, THURSDAY, NEXT_TUESDAY, LeaveType.PLANNED);

        assertThat(saved).extracting(LeaveResponse::leaveDate)
                .containsExactly(THURSDAY, NEXT_MONDAY, NEXT_TUESDAY);
        assertThat(saved).allMatch(leave -> leave.type() == LeaveType.PLANNED && leave.userId() == 2);
    }

    @Test
    void settingLeaveAgainChangesTheSameRow() {
        logInAs(2, false);
        Leave existing = leave(2, NEXT_MONDAY, LeaveType.PLANNED);
        when(userRepository.existsById(2)).thenReturn(true);
        when(leaveRepository.findByUserIdAndLeaveDateBetween(2, NEXT_MONDAY, NEXT_MONDAY)).thenReturn(List.of(existing));
        when(leaveRepository.saveAll(anyList())).thenAnswer(call -> call.getArgument(0));

        leaveService.setLeave(2, NEXT_MONDAY, NEXT_MONDAY, LeaveType.FIRST_HALF);

        assertThat(existing.getType()).isEqualTo(LeaveType.FIRST_HALF);
        verify(leaveRepository).saveAll(List.of(existing));
    }

    @Test
    void userCannotEditSomeoneElse() {
        logInAs(2, false);

        assertThatThrownBy(() -> leaveService.setLeave(3, THURSDAY, FRIDAY, LeaveType.PLANNED))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> leaveService.removeLeave(3, THURSDAY, FRIDAY))
                .isInstanceOf(AccessDeniedException.class);
        verifyNoInteractions(leaveRepository);
    }

    @Test
    void managerCanEditSomeoneElse() {
        logInAs(1, true);
        List<Leave> existing = List.of(leave(3, THURSDAY, LeaveType.PLANNED));
        when(leaveRepository.findByUserIdAndLeaveDateBetween(3, THURSDAY, FRIDAY)).thenReturn(existing);

        leaveService.removeLeave(3, THURSDAY, FRIDAY);

        verify(leaveRepository).deleteAll(existing);
    }

    @Test
    void badRangesAreRejected() {
        logInAs(2, false);
        when(userRepository.existsById(2)).thenReturn(true);

        assertThatThrownBy(() -> leaveService.setLeave(2, FRIDAY, THURSDAY, LeaveType.PLANNED))
                .isInstanceOf(InvalidLeaveException.class).hasMessageContaining("before start");
        assertThatThrownBy(() -> leaveService.setLeave(2, THURSDAY, THURSDAY.plusDays(92), LeaveType.PLANNED))
                .isInstanceOf(InvalidLeaveException.class).hasMessageContaining("at most 92 days");
        assertThatThrownBy(() -> leaveService.setLeave(2, FRIDAY.plusDays(1), FRIDAY.plusDays(2), LeaveType.PLANNED))
                .isInstanceOf(InvalidLeaveException.class).hasMessageContaining("no working day");
        verify(leaveRepository, never()).saveAll(anyList());
    }

    @Test
    void unknownUserIsRejected() {
        logInAs(1, true);
        when(userRepository.existsById(99)).thenReturn(false);

        assertThatThrownBy(() -> leaveService.setLeave(99, THURSDAY, FRIDAY, LeaveType.PLANNED))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private static Leave leave(int userId, LocalDate date, LeaveType type) {
        Leave leave = new Leave();
        leave.setUserId(userId);
        leave.setLeaveDate(date);
        leave.setType(type);
        return leave;
    }

    private static Holiday holiday(LocalDate date) {
        Holiday holiday = mock(Holiday.class);
        lenient().when(holiday.getDate()).thenReturn(date);
        return holiday;
    }

    private static void logInAs(int userId, boolean manager) {
        UserPrincipal principal = new UserPrincipal(userId, "someone@demo.com", manager);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }
}
