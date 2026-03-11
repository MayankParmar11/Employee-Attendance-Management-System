package com.Employees.Employees.Attendance.Service;

import com.Employees.Employees.Attendance.AttendanceStatus;
import com.Employees.Employees.Attendance.Entity.AttendanceEntity;
import com.Employees.Employees.Attendance.Repository.AttendanceRepository;
import com.Employees.Employees.Holidays.Entity.Holiday;
import com.Employees.Employees.Holidays.Service.HolidayService;
import com.Employees.Employees.User.Entity.User;
import com.Employees.Employees.User.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class AttendanceScheduler {

    private final UserRepository userRepository;
    private final AttendanceRepository attendanceRepository;
    private final HolidayService holidayService;

    @Scheduled(cron = "0 0 18 * * MON-FRI")
    @Transactional
    public void absentEmployee(){

        //Get today's date
        LocalDate today = LocalDate.now();

        List<User> users = userRepository.findAll();

        List<AttendanceEntity> todayAttendance = attendanceRepository.findByAttendanceDate(today);

        //Check if today is a public holiday from AllHolidays list

       // boolean isHoliday = holidayService.isHoliday(today);

        Optional<Holiday> holidayOpt = holidayService.getHolidayByDate(today);
        boolean isHoliday = holidayOpt.isPresent();

        String holidayName = null;
        if (holidayOpt.isPresent()) {
            Holiday holiday = holidayOpt.get();
            holidayName = holiday.getHolidayName();
        }



        for (User user : users){

            boolean attendanceExist = false;

            for (AttendanceEntity attendance : todayAttendance){
                if (attendance.getUser().getId().equals(user.getId())){
                    attendanceExist = true;
                    break;
                }
            }

            if (!attendanceExist) {

                AttendanceEntity attendance = new AttendanceEntity();
                attendance.setUser(user);
                attendance.setAttendanceDate(today);
                attendance.setDays(today.getDayOfWeek().toString());

                // Holiday check
                if (isHoliday) {
                    attendance.setStatus(AttendanceStatus.HOLIDAY);
                    attendance.setHolidayName(holidayName);
                    attendance.setRemarks("Holiday : " + holidayName);
                } else {
                    attendance.setStatus(AttendanceStatus.ABSENT);
                    attendance.setRemarks("ABSENT Employee");
                }

                attendance.setCheckInTime(null);
                attendance.setCheckOutTime(null);
                attendance.setWorkingHours(0.0);

                attendanceRepository.save(attendance);
            }
        }
    }
}
