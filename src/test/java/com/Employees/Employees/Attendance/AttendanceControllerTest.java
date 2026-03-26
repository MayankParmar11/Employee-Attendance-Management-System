package com.Employees.Employees.Attendance;

import com.Employees.Employees.Attendance.Conttroller.AttendanceController;
import com.Employees.Employees.Attendance.DTO.AttendanceRequestDTO;
import com.Employees.Employees.Attendance.DTO.AttendanceResponseDTO;
import com.Employees.Employees.Attendance.Service.AttendanceService;
import com.Employees.Employees.Exception.AlreadyMarkedException;
import com.Employees.Employees.Exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AttendanceController.class)
class AttendanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AttendanceService attendanceService;

    @Autowired
    private ObjectMapper objectMapper;

    private AttendanceRequestDTO validRequest;
    private AttendanceResponseDTO validResponse;

    @BeforeEach
    void setUp() {
        // Valid Request
        validRequest = new AttendanceRequestDTO();
        validRequest.setUserId(1L);
        validRequest.setAttendanceDate(LocalDate.of(2026, 3, 25));
        validRequest.setCheckInTime(LocalTime.of(9, 0));
        validRequest.setCheckOutTime(LocalTime.of(18, 0));
        validRequest.setStatus(AttendanceStatus.PRESENT);
        validRequest.setRemarks("Attendance Found");

        // Valid Response
        validResponse = new AttendanceResponseDTO();
        validResponse.setId(1L);
        validResponse.setUserId(1L);
        validResponse.setAttendanceDate(LocalDate.of(2026, 3, 25));
        validResponse.setCheckInTime(LocalTime.of(9, 0));
        validResponse.setCheckOutTime(LocalTime.of(18, 0));
        validRequest.setStatus(AttendanceStatus.PRESENT);
        validResponse.setWorkingHours(9.0);
        validResponse.setRemarks("Attendance Found");
    }

    //========================== CREATE ATTENDANCE TEST =======================
    // Success: Valid request returns 201 CREATED
    @Test
    void markAttendance_success() throws Exception {
        when(attendanceService.markAttendance(any(AttendanceRequestDTO.class)))
                .thenReturn(validResponse);

        mockMvc.perform(post("/api/attendance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.userId").value(1L))
                .andExpect(jsonPath("$.workingHours").value(9.0));
    }

    //  User not found: returns 404
    @Test
    void markAttendance_userNotFound() throws Exception {
        when(attendanceService.markAttendance(any(AttendanceRequestDTO.class)))
                .thenThrow(new ResourceNotFoundException("User", "Id", 1L));

        mockMvc.perform(post("/api/attendance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isNotFound());
    }

    //  Already marked: returns 409
    @Test
    void markAttendance_alreadyMarked() throws Exception {
        when(attendanceService.markAttendance(any(AttendanceRequestDTO.class)))
                .thenThrow(new AlreadyMarkedException("Already Marked"));

        mockMvc.perform(post("/api/attendance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isConflict())
                .andExpect(content().string("Already Marked"));
    }

    // Weekend date: returns 400
    @Test
    void markAttendance_weekend() throws Exception {
        when(attendanceService.markAttendance(any(AttendanceRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Weekend"));

        mockMvc.perform(post("/api/attendance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Weekend"));
    }

    // Holiday date: returns 400
    @Test
    void markAttendance_holiday() throws Exception {
        when(attendanceService.markAttendance(any(AttendanceRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Holiday"));

        mockMvc.perform(post("/api/attendance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Holiday"));
    }

    //  Invalid request body (empty body): returns 400
    @Test
    void markAttendance_invalidRequest_emptyBody() throws Exception {
        AttendanceRequestDTO invalidRequest = new AttendanceRequestDTO();
        // All fields null/missing

        mockMvc.perform(post("/api/attendance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    // No request body at all: returns 400
    @Test
    void markAttendance_noBody() throws Exception {
        mockMvc.perform(post("/api/attendance")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    //=========================== UPDATE ATTENDANCE TEST ==========================
    @Test
    void updateAttendance_success() throws Exception{
        when(attendanceService.updateAttendance(eq(1L), any()))
                .thenReturn(validResponse);

        mockMvc.perform(put("/api/attendance/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                         .andExpect(status().isOk());
    }

    //Attendance Not Found (404)
    @Test
    void testUpdateAttendance_NotFound() throws Exception {

        when(attendanceService.updateAttendance(eq(1L), any()))
                .thenThrow(new ResourceNotFoundException("Attendance", "id", 1L));

        mockMvc.perform(put("/api/attendance/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isNotFound());
    }

    //Invalid Input (400 Bad Request)
    @Test
    void testUpdateAttendance_InvalidInput() throws Exception {

        AttendanceRequestDTO request = new AttendanceRequestDTO();

        mockMvc.perform(put("/api/attendance/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    //Null Body (400 Bad Request)
    @Test
    void testUpdateAttendance_NullBody() throws Exception {

        mockMvc.perform(put("/api/attendance/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest());
    }

    //Invalid JSON Format (400)
    @Test
    void testUpdateAttendance_InvalidJson() throws Exception {

        mockMvc.perform(put("/api/attendance/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ invalid json }"))
                .andExpect(status().isBadRequest());
    }

    //Service Throws Exception (500)
    @Test
    void testUpdateAttendance_InternalServerError() throws Exception {

        when(attendanceService.updateAttendance(eq(1L), any()))
                .thenThrow(new RuntimeException("Something went wrong"));

        mockMvc.perform(put("/api/attendance/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isInternalServerError());
    }

    //Invalid Path Variable (400)
    @Test
    void testUpdateAttendance_InvalidPathVariable() throws Exception {

        mockMvc.perform(put("/api/attendance/abc")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest());
    }

    //Missing Path Variable
    @Test
    void testUpdateAttendance_MissingId() throws Exception {

        mockMvc.perform(put("/api/attendance/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                        .andExpect(status().isNotFound());
    }

    // Validation Failure (Custom Field Validation)
    @Test
    void testUpdateAttendance_validationFail() throws Exception{
        validRequest.setUserId(null);

        mockMvc.perform(put("/api/attendance/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                        .andExpect(status().isBadRequest());
    }

    //Unsupported Media Type (415)
    @Test
    void testUpdateAttendance_UnsupportedMediaType() throws Exception {

        mockMvc.perform(put("/api/attendance/1")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isUnsupportedMediaType());
    }

    //========================= GET ATTENDANCE BY ID TEST ============================
    // Valid ID Success
    @Test
    void testGetAttendanceById_Success() throws Exception{

        when(attendanceService.getAttendanceById(1L)).thenReturn(validResponse);

        mockMvc.perform(get("/api/attendance/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.remarks").value("Attendance Found"));
    }

    //ID Not Found - 404
    @Test
    void testGetAttendanceById_idNotFound() throws Exception {

        when(attendanceService.getAttendanceById(1L))
                .thenThrow(new ResourceNotFoundException("Attendance", "Id", 1L));

        mockMvc.perform(get("/api/attendance/1"))
                .andExpect(status().isNotFound());
    }

    //Invalid Id
    @Test
    void testGetAttendanceById_invalidId() throws Exception{

        mockMvc.perform(get("/api/attendance/abd"))
                .andExpect(status().isBadRequest());
    }

    //  SERVICE THROWS GENERIC EXCEPTION → 500
    @Test
    void testGetAttendanceById_InternalServerError() throws Exception {

        when(attendanceService.getAttendanceById(1L))
                .thenThrow(new RuntimeException("Something went wrong"));

        mockMvc.perform(get("/api/attendance/1"))
                .andExpect(status().isInternalServerError());
    }

    // VERY LARGE ID (Edge Case)
    @Test
    void testGetAttendanceById_LargeId() throws Exception {

        Long largeId = Long.MAX_VALUE;

        when(attendanceService.getAttendanceById(largeId))
                .thenReturn(validResponse);

        mockMvc.perform(get("/api/attendance/" + largeId))
                .andExpect(status().isOk());
    }

    // ZERO ID (Edge Case)
    @Test
    void testGetAttendanceById_ZeroId() throws Exception {

        when(attendanceService.getAttendanceById(0L))
                .thenThrow(new ResourceNotFoundException("Attendance", "Id", 0L));

        mockMvc.perform(get("/api/attendance/0"))
                .andExpect(status().isNotFound());
    }

    // NEGATIVE ID (Edge Case)
    @Test
    void testGetAttendanceById_NegativeId() throws Exception {

        when(attendanceService.getAttendanceById(-1L))
                .thenThrow(new ResourceNotFoundException("Attendance", "Id", -1L));

        mockMvc.perform(get("/api/attendance/-1"))
                .andExpect(status().isNotFound());
    }

    //======================= GET ALL ATTENDANCE TEST =============================
    //Success - Data Found
    @Test
    void testGetAllAttendance_Success() throws Exception {

        List<AttendanceResponseDTO> list = List.of(validResponse, validResponse);

        when(attendanceService.getAllAttendance()).thenReturn(list);

        mockMvc.perform(get("/api/attendance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].remarks").value("Attendance Found"));
    }

    //Empty List (No Data)
    @Test
    void testGetAllAttendance_EmptyList() throws Exception {

        when(attendanceService.getAllAttendance()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/attendance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));
    }

   // Service Throws Exception (Generic)
    @Test
    void testGetAllAttendance_InternalServerError() throws Exception {

        when(attendanceService.getAllAttendance())
                .thenThrow(new RuntimeException("Something went wrong"));

        mockMvc.perform(get("/api/attendance"))
                .andExpect(status().isInternalServerError());
    }

   // Service Throws Custom Exception (if you use GlobalExceptionHandler)
    @Test
    void testGetAllAttendance_CustomException() throws Exception {

        when(attendanceService.getAllAttendance())
                .thenThrow(new ResourceNotFoundException("Attendance", "data", 1L));

        mockMvc.perform(get("/api/attendance"))
                .andExpect(status().isNotFound());
    }

   // Verify Service Method Called
    @Test
    void testGetAllAttendance_VerifyServiceCall() throws Exception {

        when(attendanceService.getAllAttendance())
                .thenReturn(List.of(validResponse));

        mockMvc.perform(get("/api/attendance"))
                .andExpect(status().isOk());

        verify(attendanceService, times(1)).getAllAttendance();
    }

 //Response Content Type Check
    @Test
    void testGetAllAttendance_ContentType() throws Exception {

        when(attendanceService.getAllAttendance())
                .thenReturn(List.of(validResponse));

        mockMvc.perform(get("/api/attendance"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    //Large Data Handling
    @Test
    void testGetAllAttendance_LargeData() throws Exception {

        List<AttendanceResponseDTO> list = new ArrayList<>();

        for (int i = 0; i < 100; i++) {
            list.add(validResponse);
        }

        when(attendanceService.getAllAttendance()).thenReturn(list);

        mockMvc.perform(get("/api/attendance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(100));
    }

    //============================= GET ATTENDANCE BY USER TEST ==========================
    //SUCCESS – Data Found
    @Test
    void testGetAttendanceByUser_Success() throws Exception {

        List<AttendanceResponseDTO> list = List.of(validResponse);

        when(attendanceService.getAttendanceByUserId(1L)).thenReturn(list);

        mockMvc.perform(get("/api/attendance/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].remarks").value("Attendance Found"));
    }

    //EMPTY LIST (No Attendance but NOT error)
    @Test
    void testGetAttendanceByUser_EmptyList() throws Exception {

        when(attendanceService.getAttendanceByUserId(1L))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/attendance/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));
    }

    //USER NOT FOUND (Custom Exception)
    @Test
    void testGetAttendanceByUser_UserNotFound() throws Exception {

        when(attendanceService.getAttendanceByUserId(1L))
                .thenThrow(new ResourceNotFoundException("User", "Id", 1L));

        mockMvc.perform(get("/api/attendance/user/1"))
                .andExpect(status().isNotFound());
    }

   // INVALID PATH VARIABLE (String instead of Long)
    @Test
    void testGetAttendanceByUser_InvalidIdFormat() throws Exception {

        mockMvc.perform(get("/api/attendance/user/abc"))
                .andExpect(status().isBadRequest());
    }

    // MISSING ID (Wrong URL)
    @Test
    void testGetAttendanceByUser_MissingId() throws Exception {

        mockMvc.perform(get("/api/attendance/user/"))
                .andExpect(status().isNotFound());
    }

    //INTERNAL SERVER ERROR
    @Test
    void testGetAttendanceByUser_InternalServerError() throws Exception {

        when(attendanceService.getAttendanceByUserId(1L))
                .thenThrow(new RuntimeException("Something went wrong"));

        mockMvc.perform(get("/api/attendance/user/1"))
                .andExpect(status().isInternalServerError());
    }

    //VERY LARGE ID (Edge Case)
    @Test
    void testGetAttendanceByUser_LargeId() throws Exception {

        when(attendanceService.getAttendanceByUserId(Long.MAX_VALUE))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/attendance/user/" + Long.MAX_VALUE))
                .andExpect(status().isOk());
    }

    //================================= GET ATTENDANCE BY DATE ==================================

    //  Success Case (Valid Date, Data Found)
    @Test
    void testGetAttendanceByDate_Success() throws Exception {

        List<AttendanceResponseDTO> list = List.of(validResponse);

        when(attendanceService.getAttendanceByDate(LocalDate.now()))
                .thenReturn(list);

        mockMvc.perform(get("/api/attendance/date/" + LocalDate.now()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }

    //  Empty List (No Data Found)
    @Test
    void testGetAttendanceByDate_EmptyList() throws Exception {

        when(attendanceService.getAttendanceByDate(LocalDate.now()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/attendance/date/" + LocalDate.now()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));
    }

    //  Invalid Date Format
    @Test
    void testGetAttendanceByDate_InvalidDateFormat() throws Exception {

        mockMvc.perform(get("/api/attendance/date/invalid-date"))
                .andExpect(status().isBadRequest());
    }

    //  Null Date (Not Possible Directly but simulate wrong path)
    @Test
    void testGetAttendanceByDate_MissingDate() throws Exception {

        mockMvc.perform(get("/api/attendance/date/"))
                .andExpect(status().isNotFound());
    }

    //  Service Throws Exception
    @Test
    void testGetAttendanceByDate_ServiceException() throws Exception {

        when(attendanceService.getAttendanceByDate(LocalDate.now()))
                .thenThrow(new RuntimeException("Something went wrong"));

        mockMvc.perform(get("/api/attendance/date/" + LocalDate.now()))
                .andExpect(status().isInternalServerError());
    }

    //  Future Date Case
    @Test
    void testGetAttendanceByDate_FutureDate() throws Exception {

        LocalDate futureDate = LocalDate.now().plusDays(10);

        when(attendanceService.getAttendanceByDate(futureDate))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/attendance/date/" + futureDate))
                .andExpect(status().isOk());
    }

    //  Past Date Case
    @Test
    void testGetAttendanceByDate_PastDate() throws Exception {

        LocalDate pastDate = LocalDate.now().minusDays(10);

        when(attendanceService.getAttendanceByDate(pastDate))
                .thenReturn(List.of(validResponse));

        mockMvc.perform(get("/api/attendance/date/" + pastDate))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }

    //  Large Data List
    @Test
    void testGetAttendanceByDate_LargeData() throws Exception {

        List<AttendanceResponseDTO> list = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            list.add(validResponse);
        }

        when(attendanceService.getAttendanceByDate(LocalDate.now()))
                .thenReturn(list);

        mockMvc.perform(get("/api/attendance/date/" + LocalDate.now()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(50));
    }

    //  Verify Service Called
    @Test
    void testGetAttendanceByDate_VerifyServiceCall() throws Exception {

        LocalDate date = LocalDate.now();

        when(attendanceService.getAttendanceByDate(date))
                .thenReturn(List.of(validResponse));

        mockMvc.perform(get("/api/attendance/date/" + date))
                .andExpect(status().isOk());

        verify(attendanceService, times(1)).getAttendanceByDate(date);
    }

    //============================== GET ATTENDANCE BY RANGE TEST ===============================
    @Test
    void testGetAttendanceByRange_Success() throws Exception{
        List<AttendanceResponseDTO> list = List.of(validResponse);

        when(attendanceService.getAttendanceByDateRange(
                eq(1L),
                eq(LocalDate.of(2026, 1, 1)),
                eq(LocalDate.of(2026, 1, 10))
        )).thenReturn(list);

        mockMvc.perform(get("/api/attendance/user/1/range")
                        .param("startDate", "2024-01-01")
                        .param("endDate", "2024-01-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }

    //Empty List Return
    @Test
    void testGetAttendanceByRange_EmptyRange() throws Exception{
        when(attendanceService.getAttendanceByDateRange(anyLong(), any(), any()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/attendance/user/1/range")
                        .param("startDate", "2024-01-01")
                        .param("endDate", "2024-01-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));
    }

    //User Not Found Exception
    @Test
    void testGetAttendanceByRange_UserNotFound() throws Exception{

        when(attendanceService.getAttendanceByDateRange(anyLong(), any(), any()))
                .thenThrow(new ResourceNotFoundException("User" , "Id" , 1L));

        mockMvc.perform(get("/api/attendance/user/1/range")
                        .param("startDate", "2025-01-01")
                        .param("endDate", "2025-01-10"))
                      .andExpect(status().isNotFound());
    }

    // Invalid Date Format
    @Test
    void testGetAttendanceByDateRange_InvalidDateFormat() throws Exception {

        mockMvc.perform(get("/api/attendance/user/1/range")
                        .param("startDate", "invalid-date")
                        .param("endDate", "2025-01-10"))
                .andExpect(status().isBadRequest());
    }

   // Missing startDate
    @Test
    void testGetAttendanceByDateRange_MissingStartDate() throws Exception {

        mockMvc.perform(get("/api/attendance/user/1/range")
                        .param("endDate", "2025-01-10"))
                .andExpect(status().isBadRequest());
    }

   // Missing endDate
    @Test
    void testGetAttendanceByDateRange_MissingEndDate() throws Exception {

        mockMvc.perform(get("/api/attendance/user/1/range")
                        .param("startDate", "2025-01-01"))
                .andExpect(status().isBadRequest());
    }

    //Both Dates Missing
    @Test
    void testGetAttendanceByDateRange_MissingBothDates() throws Exception {

        mockMvc.perform(get("/api/attendance/user/1/range"))
                .andExpect(status().isBadRequest());
    }

    //startDate > endDate (Logical Error)
    @Test
    void testGetAttendanceByDateRange_StartDateAfterEndDate() throws Exception {

        when(attendanceService.getAttendanceByDateRange(anyLong(), any(), any()))
                .thenThrow(new IllegalArgumentException("Start date cannot be after end date"));

        mockMvc.perform(get("/api/attendance/user/1/range")
                        .param("startDate", "2025-01-10")
                        .param("endDate", "2025-01-01"))
                .andExpect(status().isBadRequest());
    }

   // Negative userId
    @Test
    void testGetAttendanceByDateRange_InvalidUserId() throws Exception {

        mockMvc.perform(get("/api/attendance/user/-1/range")
                        .param("startDate", "2025-01-01")
                        .param("endDate", "2025-01-10"))
                .andExpect(status().isBadRequest());
    }

    //Service Throws Generic Exception
    @Test
    void testGetAttendanceByDateRange_InternalServerError() throws Exception {

        when(attendanceService.getAttendanceByDateRange(anyLong(), any(), any()))
                .thenThrow(new RuntimeException("Something went wrong"));

        mockMvc.perform(get("/api/attendance/user/1/range")
                        .param("startDate", "2025-01-01")
                        .param("endDate", "2025-01-10"))
                .andExpect(status().isInternalServerError());
    }

    //============================== GET ATTENDANCE BY STAUS TEST ==================================
    @Test
    void getAttendanceByStatus_Success() throws Exception{

        List<AttendanceResponseDTO> list = List.of(validResponse);

        when(attendanceService.getAttendanceByStatus(AttendanceStatus.PRESENT))
                .thenReturn(list);

        mockMvc.perform(get("/api/attendance/status/PRESENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].remarks").value("Attendance Found"));

    }

    //No data found(Empty List)
    @Test
    void getAttendanceByStatus_noDataFound() throws Exception{

        when(attendanceService.getAttendanceByStatus(AttendanceStatus.ABSENT))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/attendance/status/ABSENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));
    }

    // Invalid Enum Value (Wrong Status)
    @Test
    void getAttendanceByStatus_invalidStatus() throws Exception{

        mockMvc.perform(get("/api/attendance/status/INVALID"))
                .andExpect(status().isBadRequest());
    }

    //Service Throws Exception
    @Test
    void getAttendanceByStatus_Exception() throws Exception{

        when(attendanceService.getAttendanceByStatus(AttendanceStatus.PRESENT))
                .thenThrow(new RuntimeException("Something went wrong"));

        mockMvc.perform(get("/api/attendance/status/PRESENT"))
                .andExpect(status().isInternalServerError());
    }

    //Custom Exception (Resource Not Found)
    @Test
    void getAttendanceByStatus_customException() throws Exception{

        when(attendanceService.getAttendanceByStatus(AttendanceStatus.ABSENT))
                .thenThrow(new ResourceNotFoundException("Attendance", "status", 1L));

        mockMvc.perform(get("/api/attendance/status/ABSENT"))
                .andExpect(status().isNotFound());

    }

    //Case Sensitivity Check
    @Test
    void getAttendanceByStatus_LowerCase() throws Exception{

        mockMvc.perform(get("/api/attendance/status/present"))
                .andExpect(status().isBadRequest());
    }

    //Null / Missing Path Variable
    @Test
    void getAttendanceByStatus_MissingStatus() throws Exception{

        mockMvc.perform(get("/api/attendance/status/"))
                .andExpect(status().isNotFound());
    }


}
