package com.Employees.Employees.Attendance.Conttroller;

import com.Employees.Employees.Attendance.AttendanceStatus;
import com.Employees.Employees.Attendance.DTO.AttendanceRequestDTO;
import com.Employees.Employees.Attendance.DTO.AttendanceResponseDTO;
import com.Employees.Employees.Attendance.DTO.StatisticsResponseDTO;
import com.Employees.Employees.Attendance.Service.AttendanceService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping
    public ResponseEntity<AttendanceResponseDTO>
        markAttendance(@Valid @RequestBody AttendanceRequestDTO request){
        AttendanceResponseDTO response = attendanceService.markAttendance(request);
        return new ResponseEntity<>(response , HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AttendanceResponseDTO>
        UpdateAttendance(@PathVariable Long id , @Valid @RequestBody AttendanceRequestDTO request){

        AttendanceResponseDTO response = attendanceService.updateAttendance(id, request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AttendanceResponseDTO> getAttendanceById(@PathVariable Long id){

        AttendanceResponseDTO response = attendanceService.getAttendanceById(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<AttendanceResponseDTO>> getAllAttendance() {
        List<AttendanceResponseDTO> responses = attendanceService.getAllAttendance();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/user/{Id}")
    public ResponseEntity<List<AttendanceResponseDTO>> getAttendanceByUser(@PathVariable Long Id){
        List<AttendanceResponseDTO> response = attendanceService.getAttendanceByUserId(Id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/date/{date}")
    public ResponseEntity<List<AttendanceResponseDTO>> getAttendanceByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<AttendanceResponseDTO> responses = attendanceService.getAttendanceByDate(date);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/user/{userId}/range")
    public ResponseEntity<List<AttendanceResponseDTO>> getAttendanceByDateRange(
            @PathVariable @Min(1) Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<AttendanceResponseDTO> responses = attendanceService.getAttendanceByDateRange(userId, startDate, endDate);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<AttendanceResponseDTO>> getAttendanceByStatus(@PathVariable AttendanceStatus status) {
        List<AttendanceResponseDTO> responses = attendanceService.getAttendanceByStatus(status);
        return ResponseEntity.ok(responses);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAttendance(@PathVariable Long id) {
        attendanceService.deleteAttendance(id);
        return ResponseEntity.ok("Attendance successfully deleted");
    }

    @PostMapping("/check-in/{userId}")
    public ResponseEntity<AttendanceResponseDTO> checkIn(@PathVariable Long userId) {
        AttendanceResponseDTO response = attendanceService.checkIn(userId);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/check-out/{userId}")
    public ResponseEntity<AttendanceResponseDTO> checkOut(@PathVariable Long userId) {
        AttendanceResponseDTO response = attendanceService.checkOut(userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}/monthly")
    public ResponseEntity<List<AttendanceResponseDTO>> getMonthlyAttendance(
            @PathVariable Long userId,
            @RequestParam int year,
            @RequestParam int month) {
        List<AttendanceResponseDTO> responses = attendanceService.getMonthlyAttendance(userId, year, month);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/user/{userId}/statistics")
    public ResponseEntity<StatisticsResponseDTO> getAttendanceStatistics(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        StatisticsResponseDTO statistics =
                attendanceService.getAttendanceStatistics(userId, startDate, endDate);
        return ResponseEntity.ok(statistics);
    }
}
