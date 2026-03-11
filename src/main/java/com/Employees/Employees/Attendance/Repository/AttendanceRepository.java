package com.Employees.Employees.Attendance.Repository;

import com.Employees.Employees.Attendance.AttendanceStatus;
import com.Employees.Employees.Attendance.Entity.AttendanceEntity;
//import org.hibernate.mapping.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<AttendanceEntity , Long> {

    //Find for Attendance User ID AND DATA
    Optional<AttendanceEntity> findByUserIdAndAttendanceDate(Long userId, LocalDate attendanceDate);

    List<AttendanceEntity> findByUserId(Long userId);

    // Date range  ma attendance records
    @Query("SELECT a FROM AttendanceEntity a WHERE a.user.id = :userId " +
            "AND a.attendanceDate BETWEEN :startDate AND :endDate")
    List<AttendanceEntity> findByUserIdAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    //Attendance Records to all Specific data
    List<AttendanceEntity> findByAttendanceDate(LocalDate attendanceDate);

    // Status  filter
    List<AttendanceEntity> findByStatus(AttendanceStatus status);


}
