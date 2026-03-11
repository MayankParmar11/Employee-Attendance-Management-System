package com.Employees.Employees.Attendance.DTO;

import com.Employees.Employees.Attendance.AttendanceStatus;
import com.Employees.Employees.User.Entity.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceRequestDTO {

    @NotNull(message = "User Id Must be Required")
    private Long userId;

    @NotNull(message = "Attendance Data Must be Required")
    @PastOrPresent(message = "Attendance Date not in Future")
    private LocalDate attendanceDate;

    @NotNull(message = "Check In Time must be Required")
    private LocalTime checkInTime;

    @NotNull(message = "Check out time must be Required")
    private LocalTime checkOutTime;

    private DayOfWeek days;

  //  @NotNull(message = "Working Hours must be Required")
    @DecimalMin(value = "0.0" , message = "Working hours must be 0")
    @DecimalMax(value = "16.0" , message = "Working hours should not exceed 16.")
    private Double workingHours;

    @NotNull(message = "Status must be Required")
    private AttendanceStatus status;

    @Size(max = 500 , message = "Remarks must be more than 500 characters.")
    private String remarks;



}
