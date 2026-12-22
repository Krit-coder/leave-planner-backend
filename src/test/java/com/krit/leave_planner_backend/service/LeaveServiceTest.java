package com.krit.leave_planner_backend.service;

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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeaveServiceTest {

    private static final LocalDate MONDAY = LocalDate.of(2027, 1, 4);
    private static final LocalDate SATURDAY = LocalDate.of(2027, 1, 9);

    @Mock LeaveRepository leaveRepository;
    @Mock UserRepository userRepository;
    @Mock HolidayRepository holidayRepository;
    @InjectMocks LeaveService leaveService;

    @AfterEach
    void logOut() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void userCanAddLeaveToOwnCalendar() {
        logInAs(2, false);
        when(userRepository.existsById(2)).thenReturn(true);
        when(leaveRepository.findByUserIdAndLeaveDate(2, MONDAY)).thenReturn(Optional.empty());
        when(leaveRepository.save(any(Leave.class))).thenAnswer(call -> call.getArgument(0));

        var saved = leaveService.setLeave(2, MONDAY, LeaveType.PLANNED);

        assertThat(saved.userId()).isEqualTo(2);
        assertThat(saved.leaveDate()).isEqualTo(MONDAY);
        assertThat(saved.type()).isEqualTo(LeaveType.PLANNED);
    }

    @Test
    void settingLeaveAgainChangesTheSameRow() {
        logInAs(2, false);
        Leave existing = new Leave();
        existing.setUserId(2);
        existing.setLeaveDate(MONDAY);
        existing.setType(LeaveType.PLANNED);
        when(userRepository.existsById(2)).thenReturn(true);
        when(leaveRepository.findByUserIdAndLeaveDate(2, MONDAY)).thenReturn(Optional.of(existing));
        when(leaveRepository.save(existing)).thenReturn(existing);

        leaveService.setLeave(2, MONDAY, LeaveType.FIRST_HALF);

        assertThat(existing.getType()).isEqualTo(LeaveType.FIRST_HALF);
        verify(leaveRepository).save(existing);
    }

    @Test
    void userCannotEditSomeoneElse() {
        logInAs(2, false);

        assertThatThrownBy(() -> leaveService.setLeave(3, MONDAY, LeaveType.PLANNED))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> leaveService.removeLeave(3, MONDAY))
                .isInstanceOf(AccessDeniedException.class);
        verifyNoInteractions(leaveRepository);
    }

    @Test
    void managerCanEditSomeoneElse() {
        logInAs(1, true);
        Leave existing = new Leave();
        when(leaveRepository.findByUserIdAndLeaveDate(3, MONDAY)).thenReturn(Optional.of(existing));

        leaveService.removeLeave(3, MONDAY);

        verify(leaveRepository).delete(existing);
    }

    @Test
    void weekendsAndHolidaysAreRejected() {
        logInAs(2, false);
        when(userRepository.existsById(2)).thenReturn(true);
        when(holidayRepository.existsById(MONDAY)).thenReturn(true);

        assertThatThrownBy(() -> leaveService.setLeave(2, SATURDAY, LeaveType.PLANNED))
                .isInstanceOf(InvalidLeaveException.class).hasMessageContaining("weekend");
        assertThatThrownBy(() -> leaveService.setLeave(2, MONDAY, LeaveType.PLANNED))
                .isInstanceOf(InvalidLeaveException.class).hasMessageContaining("holiday");
        verify(leaveRepository, never()).save(any());
    }

    @Test
    void unknownUserIsRejected() {
        logInAs(1, true);
        when(userRepository.existsById(99)).thenReturn(false);

        assertThatThrownBy(() -> leaveService.setLeave(99, MONDAY, LeaveType.PLANNED))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private static void logInAs(int userId, boolean manager) {
        UserPrincipal principal = new UserPrincipal(userId, "someone@demo.com", manager);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }
}
