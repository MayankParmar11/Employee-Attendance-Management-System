package com.Employees.Employees.Holidays.Repository;

import com.Employees.Employees.Holidays.Entity.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface HolidayRepository extends JpaRepository<Holiday, Long> {

    Optional<Holiday> findByHolidayDate(LocalDate date);

  //  boolean existsByDate(LocalDate date);
  boolean existsByHolidayDate(LocalDate holidayDate);
}
