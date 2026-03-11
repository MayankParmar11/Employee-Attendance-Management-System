package com.Employees.Employees.Attendance.DTO;

import com.Employees.Employees.Attendance.AttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceResponseDTO {

    private Long id;

    private Long userId;

    private String userName;

    private LocalDate attendanceDate;

    private LocalTime checkInTime;

    private LocalTime checkOutTime;

    private Double workingHours;

    private String days;

    private AttendanceStatus status;

    private String remarks;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;


}
