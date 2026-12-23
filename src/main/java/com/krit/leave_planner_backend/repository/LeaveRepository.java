package com.krit.leave_planner_backend.repository;

import com.krit.leave_planner_backend.entity.Leave;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface LeaveRepository extends JpaRepository<Leave, Long> {

    List<Leave> findByLeaveDateBetweenOrderByLeaveDate(LocalDate start, LocalDate end);

    List<Leave> findByUserIdAndLeaveDateBetween(Integer userId, LocalDate start, LocalDate end);
}
