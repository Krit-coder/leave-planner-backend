package com.krit.leave_planner_backend.repository;

import com.krit.leave_planner_backend.entity.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface HolidayRepository extends JpaRepository<Holiday, LocalDate> {

    List<Holiday> findByDateBetweenOrderByDate(LocalDate start, LocalDate end);
}
