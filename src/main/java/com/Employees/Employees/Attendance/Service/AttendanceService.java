package com.Employees.Employees.Attendance.Service;

import com.Employees.Employees.Attendance.AttendanceStatus;
import com.Employees.Employees.Attendance.DTO.AttendanceRequestDTO;
import com.Employees.Employees.Attendance.DTO.AttendanceResponseDTO;
import com.Employees.Employees.Attendance.DTO.StatisticsResponseDTO;
import com.Employees.Employees.Attendance.Entity.AttendanceEntity;
import com.Employees.Employees.Attendance.Repository.AttendanceRepository;
import com.Employees.Employees.Exception.AlreadyMarkedException;
import com.Employees.Employees.Exception.ResourceNotFoundException;
import com.Employees.Employees.Holidays.Entity.Holiday;
import com.Employees.Employees.Holidays.Service.HolidayService;
import com.Employees.Employees.User.Entity.User;
import com.Employees.Employees.User.Repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;

    private final UserRepository userRepository;

    private final ModelMapper modelMapper;

    private final HolidayService holidayService;


    public AttendanceService(AttendanceRepository attendanceRepository, UserRepository userRepository, ModelMapper modelMapper, HolidayService holidayService) {
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
        this.holidayService = holidayService;
    }

    @Transactional
    public AttendanceResponseDTO markAttendance(AttendanceRequestDTO request){

        //Weekend & Holiday Validations
        validateWeekendAndHoliday  (request.getAttendanceDate());

        //Check if User exists in database
        User user ;
        Optional<User> userOptional = userRepository.findById(request.getUserId());

        if (userOptional.isPresent()) {
            user = userOptional.get();
        } else {
            throw new ResourceNotFoundException("User", "Id", request.getUserId());
        }

        //Check duplicate attendance for same date
        Optional<AttendanceEntity> existingAttendance = attendanceRepository
                .findByUserIdAndAttendanceDate(request.getUserId(), request.getAttendanceDate());


        if (existingAttendance.isPresent()) {
            throw new AlreadyMarkedException("Already Marked");
        }

        // Convert DTO to Entity using ModelMapper
        AttendanceEntity attendance = modelMapper.map(request, AttendanceEntity.class);
        attendance.setUser(user);

        // Calculate working hours if check-in and check-out both present
        if (request.getCheckInTime() != null && request.getCheckOutTime() != null) {
            double hours = calculateWorkingHours(request.getCheckInTime(), request.getCheckOutTime());
            attendance.setWorkingHours(hours);
        } else {
            attendance.setWorkingHours(request.getWorkingHours());
        }

        // Days set
            attendance.setDays(request.getAttendanceDate().getDayOfWeek().toString());


        //Save and return response
        AttendanceEntity savedAttendance = attendanceRepository.save(attendance);
        return mapToResponse(savedAttendance);
    }

//UPDATE ATTENDANCE
    @Transactional
    public AttendanceResponseDTO updateAttendance(Long id, AttendanceRequestDTO request) {

        // If new date provided, validate Weekend & Holiday
        if (request.getAttendanceDate() !=null) {
            validateWeekendAndHoliday  (request.getAttendanceDate());
        }

       // Check if Attendance record exists
        AttendanceEntity attendance ;
        Optional<AttendanceEntity> attendanceOptional = attendanceRepository.findById(id);
        if (attendanceOptional.isPresent()){
            attendance = attendanceOptional.get();
        }else {
            throw new ResourceNotFoundException("Attendance" , "id" , id);
        }


        // Update non-null fields using ModelMapper
        modelMapper.map(request, attendance);


        //If userId changed, update User reference
        if (request.getUserId() != null && !request.getUserId().equals(attendance.getUser().getId())) {
            User user ;
            Optional<User> userOptional = userRepository.findById(request.getUserId());
            if (userOptional.isPresent()) {
                user = userOptional.get();
            } else {
                throw new ResourceNotFoundException("User", "id", request.getUserId());
            }

            attendance.setUser(user);
        }

        //Update day name if date changed
        if (request.getAttendanceDate() != null) {
            attendance.setDays(request.getAttendanceDate().getDayOfWeek().toString());
        }

        // Recalculate working hours
        if (attendance.getCheckInTime() != null && attendance.getCheckOutTime() != null) {
            double hours = calculateWorkingHours(attendance.getCheckInTime(), attendance.getCheckOutTime());
            attendance.setWorkingHours(hours);
        }

        // Save and return response
        AttendanceEntity updatedAttendance = attendanceRepository.save(attendance);
        return mapToResponse(updatedAttendance);

    }

// GET ATTENDANCE BY ID
    public AttendanceResponseDTO getAttendanceById(Long id){
        // Find attendance by ID or throw exception
        Optional<AttendanceEntity> OptionalAttendance = attendanceRepository.findById(id);

        AttendanceEntity attendance;
        if (OptionalAttendance.isPresent()){
            attendance = OptionalAttendance.get();
        }else {
            throw new ResourceNotFoundException("Attendance", "id", id);
        }

      AttendanceResponseDTO response = mapToResponse(attendance);

       return response;
    }


// GET ALL ATTENDANCE
    public List<AttendanceResponseDTO> getAllAttendance(){
        List<AttendanceEntity> attendanceList = attendanceRepository.findAll();
        List<AttendanceResponseDTO> responseList = new ArrayList<>();

        for (AttendanceEntity attendance : attendanceList){
            AttendanceResponseDTO dto = mapToResponse(attendance);
            responseList.add(dto);
        }
        return responseList;
    }

// GET ATTENDANCE BY USER ID
    public List<AttendanceResponseDTO> getAttendanceByUserId(Long userId){

        if (!userRepository.existsById(userId)){
            throw new ResourceNotFoundException("User" , "Id" , userId);
        }

        List<AttendanceEntity> attendancelist = attendanceRepository.findByUserId(userId);

        List<AttendanceResponseDTO> responselist = new ArrayList<>();

        for (AttendanceEntity attendance : attendancelist){
            AttendanceResponseDTO dto = mapToResponse(attendance);
            responselist.add(dto);
        }

        return responselist;
    }

// GET ATTENDANCE BY DATE
    public List<AttendanceResponseDTO> getAttendanceByDate(LocalDate date) {
        // Fetch data from Repository
        List<AttendanceEntity> attendanceList = attendanceRepository.findByAttendanceDate(date);

        //Create Empty list for response
        List<AttendanceResponseDTO> responseList = new ArrayList<>();

        // Convert every attendance with a loop
        for (AttendanceEntity attendance : attendanceList) {
            AttendanceResponseDTO dto = mapToResponse(attendance);
            responseList.add(dto);
        }

        return responseList;
    }

    // GET ATTENDANCE BY DATE RANGE
    public List<AttendanceResponseDTO> getAttendanceByDateRange
            (Long userId, LocalDate startDate, LocalDate endDate) {
        // User exists OR Not check
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", "id", userId);
        }

        List<AttendanceEntity> attendanceList = attendanceRepository.findByUserIdAndDateRange(userId, startDate, endDate);

        List<AttendanceResponseDTO> responseList = new ArrayList<>();

        for (AttendanceEntity attendanceEntity : attendanceList) {
            responseList.add(mapToResponse(attendanceEntity));
        }

        return responseList;
    }

//GET ATTENDANCE BY STATUS
    public List<AttendanceResponseDTO> getAttendanceByStatus(AttendanceStatus status){

        List<AttendanceEntity> attendanceList = attendanceRepository.findByStatus(status);

        List<AttendanceResponseDTO> responseList  = new ArrayList<>();

        for (AttendanceEntity attendanceEntity : attendanceList) {
            responseList.add(mapToResponse(attendanceEntity));
        }

        return responseList;
    }

    // DELETE ATTENDANCE
    @Transactional
    public void deleteAttendance(Long id) {
        if (!attendanceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Attendance", "id", id);
        }
        attendanceRepository.deleteById(id);
    }

    // CHECK IN
    @Transactional
    public AttendanceResponseDTO checkIn(Long userId) {
        User user;
        Optional<User> userOptional = userRepository.findById(userId);

        if (userOptional.isPresent()) {
            user = userOptional.get();
        } else {
            throw new ResourceNotFoundException("User", "Id", userId);
        }

        LocalDate today = LocalDate.now();

        // Validate Weekend & Holiday - check-in not allowed
        validateWeekendAndHoliday  (today);


        // Check if already checked in today
        attendanceRepository.findByUserIdAndAttendanceDate(userId, today)
                .ifPresent(a -> {
                    throw new RuntimeException("Today already check in :" + userId);
                });

        //Create new attendance record with PRESENT status
        AttendanceEntity attendance = new AttendanceEntity();
        attendance.setUser(user);
        attendance.setAttendanceDate(today);
        attendance.setCheckInTime(LocalTime.now());
        attendance.setStatus(AttendanceStatus.PRESENT);
        attendance.setDays(today.getDayOfWeek().toString());

        //Save and return response
        AttendanceEntity savedAttendance = attendanceRepository.save(attendance);
        return mapToResponse(savedAttendance);
    }

//CHECK OUT
    @Transactional
    public AttendanceResponseDTO checkOut(Long userId) {
    LocalDate today = LocalDate.now();

    Optional<AttendanceEntity> optionalAttendance = attendanceRepository
            .findByUserIdAndAttendanceDate(userId, today);

    AttendanceEntity attendance;


    if (optionalAttendance.isPresent()) {
        attendance = optionalAttendance.get();
    } else {
        throw new RuntimeException("Today Nor found Check in Record");
    }

    //Check if already checked out
    if (attendance.getCheckOutTime() != null) {
        throw new RuntimeException("You are already check out");
    }

    //Set check-out time
    attendance.setCheckOutTime(LocalTime.now());

        //Calculate total working hours
        if (attendance.getCheckInTime() != null && attendance.getCheckOutTime() != null) {

            double hours = calculateWorkingHours(
                    attendance.getCheckInTime(),
                    attendance.getCheckOutTime()
            );

            attendance.setWorkingHours(hours);
        } else {
            attendance.setWorkingHours(0.0);
        }

        //Save and return response
        AttendanceEntity updatedAttendance = attendanceRepository.save(attendance);
    return mapToResponse(updatedAttendance);

}


    public List<AttendanceResponseDTO> getMonthlyAttendance(Long userId, int year, int month) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", "id", userId);
        }

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);

        List<AttendanceEntity> attendanceEntity = attendanceRepository
                .findByUserIdAndDateRange(userId, startDate, endDate);

        List<AttendanceResponseDTO> attendanceResponseList = new ArrayList<>();

        for (AttendanceEntity a: attendanceEntity){
            AttendanceResponseDTO dto = mapToResponse(a);
            attendanceResponseList.add(dto);
        }
        return attendanceResponseList;
    }

    // Attendance statistics
    public StatisticsResponseDTO getAttendanceStatistics(Long userId, LocalDate startDate, LocalDate endDate) {

        // Fetch all records in given date range
        List<AttendanceEntity> attendances = attendanceRepository
                .findByUserIdAndDateRange(userId, startDate, endDate);

//        long presentDays = attendances.stream()
//                .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
//                .count();

        long presentDays = 0;

        for (AttendanceEntity a : attendances) {
            if (a.getStatus() == AttendanceStatus.PRESENT) {
                presentDays++;
            }
        }

        long absentDays = 0;
        for (AttendanceEntity b : attendances){
            if (b.getStatus() == AttendanceStatus.ABSENT){
                absentDays++;
            }
        }

        long leaveDays = 0;

        for (AttendanceEntity l : attendances){
            if (l.getStatus() == AttendanceStatus.LEAVE){
                leaveDays++;
            }
        }

        long halfDays = 0;

        for (AttendanceEntity h : attendances){
            if (h.getStatus() == AttendanceStatus.HALF_DAY){
                halfDays++;
            }
        }

        long WorkFromHome = 0;

        for (AttendanceEntity w : attendances){
            if (w.getStatus() == AttendanceStatus.WORK_FROM_HOME){
                WorkFromHome++;
            }
        }

        double totalWorkingHours = 0.0;

        for (AttendanceEntity attendance : attendances) {
            if (attendance.getWorkingHours() != null) {
                totalWorkingHours += attendance.getWorkingHours();
            }
        }

        return new StatisticsResponseDTO
                (presentDays, absentDays, leaveDays, halfDays,  WorkFromHome, totalWorkingHours );
    }

    // HELPER: Weekend & Holiday Validation
    // Make an exception if it is a Saturday, Sunday or public holiday.
    private void validateWeekendAndHoliday  (LocalDate date){
        DayOfWeek days = date.getDayOfWeek();
            if (days == DayOfWeek.SATURDAY || days == DayOfWeek.SUNDAY){
                throw new RuntimeException("Attendance Cannot be marked on Weekend");
            }
            validateHoliday(date);
    }

    private void  validateHoliday(LocalDate date){
        Optional<Holiday> optionalHoliday = holidayService.getHolidayByDate(date);

        if (optionalHoliday.isPresent()){

            String holidayName = optionalHoliday.get().getHolidayName();

            throw  new RuntimeException("Attendance Cannot be marked on Holiday: " + holidayName);
        }
    }

    // Helper method: Working hours for calculate
    private double calculateWorkingHours(LocalTime checkIn, LocalTime checkOut) {
        Duration duration = Duration.between(checkIn, checkOut);
        return Math.round(duration.toMinutes() / 60.0 * 100.0) / 100.0; // 2 decimal places
    }

    // Helper method: Entity NE Response in DTO for convert  (ModelMapper use)
    private AttendanceResponseDTO mapToResponse(AttendanceEntity attendance) {
        AttendanceResponseDTO response = modelMapper.map(attendance, AttendanceResponseDTO.class);


        response.setUserId(attendance.getUser().getId());
        response.setUserName(attendance.getUser().getName());

        return response;
    }

}
