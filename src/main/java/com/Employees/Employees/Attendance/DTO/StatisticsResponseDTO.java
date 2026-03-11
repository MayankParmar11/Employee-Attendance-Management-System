package com.Employees.Employees.Attendance.DTO;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsResponseDTO {
    private long presentDays;
    private long absentDays;
    private long leaveDays;
    private long halfDays;
    private long workFromHome;
    private double totalWorkingHours;


}
