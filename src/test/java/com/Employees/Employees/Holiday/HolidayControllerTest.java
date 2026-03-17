package com.Employees.Employees.Holiday;

import com.Employees.Employees.Exception.ResourceNotFoundException;
import com.Employees.Employees.Holidays.Controller.HolidayController;
import com.Employees.Employees.Holidays.DTO.HolidayRequestDTO;
import com.Employees.Employees.Holidays.DTO.HolidayResponseDTO;
import com.Employees.Employees.Holidays.Service.HolidayService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HolidayController.class)
public class HolidayControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HolidayService holidayService;

    @Autowired
    private HolidayController holidayController;

    @Autowired
    private ObjectMapper objectMapper;

    //=============== POST MAPPING  ->   CREATE HOLIDAY TEST CASES ==============
    @Test
    void createHoliday_ShouldReturn201_WhenRequestIsValid() throws Exception {

        HolidayRequestDTO request = new HolidayRequestDTO();
        request.setHolidayName("Holi");
        request.setHolidayDate(LocalDate.of(2026, 3, 4));
        request.setDescription("Holi......");

        HolidayResponseDTO response = new HolidayResponseDTO();
        response.setId(1L);
        response.setHolidayName("Holi");
        response.setHolidayDate(LocalDate.of(2026, 3, 4));
        response.setDescription("Holi.....");

        when(holidayService.createHoliday(any(HolidayRequestDTO.class)))
                .thenReturn(response);

        String requestJson = objectMapper.writeValueAsString(request);
        mockMvc.perform(post("/holiday/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.holidayName").value("Holi"))
                .andExpect(jsonPath("$.description").value("Holi....."));

    }

    @Test
    void createHoliday_ShouldReturnCorrectResponseBody_WhenRequestIsValid() throws Exception {
        HolidayRequestDTO request = new HolidayRequestDTO();
        request.setHolidayName("Holi");
        request.setHolidayDate(LocalDate.of(2026, 3, 4));

        HolidayResponseDTO response = new HolidayResponseDTO();
        response.setId(2L);
        response.setHolidayName("Holi");
        response.setHolidayDate(LocalDate.of(2026, 3, 4));
        request.setDescription("Festival of Colors");

        when(holidayService.createHoliday(any(HolidayRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/holiday/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

    }

    //NULL NAME
    @Test
    void createHoliday_ShouldReturn400_WhenNameIsNull() throws Exception {

        HolidayRequestDTO request = new HolidayRequestDTO();
        request.setHolidayName(null);
        request.setHolidayDate(LocalDate.of(2026, 1, 1));
        request.setDescription("Festival of Colors");

        mockMvc.perform(post("/holiday/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createHoliday_ShouldReturn400_WhenRequestBodyIsEmpty() throws Exception {

        mockMvc.perform(post("/holiday/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createHoliday_ShouldReturn500_WhenServiceThrowsException() throws Exception {

        HolidayRequestDTO request = new HolidayRequestDTO();
        request.setHolidayName("Navratri");
        request.setHolidayDate(LocalDate.of(2024, 10, 3));
        request.setDescription("Festival of Colors");

        // Service exception throw કરે
        when(holidayService.createHoliday(any(HolidayRequestDTO.class)))
                .thenThrow(new RuntimeException("Something went wrong"));

        mockMvc.perform(post("/holiday/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void createHoliday_ShouldCallServiceOnce_WhenRequestIsValid() throws Exception {

        HolidayRequestDTO request = new HolidayRequestDTO();
        request.setHolidayName("Ram Navmi");
        request.setHolidayDate(LocalDate.of(2024, 4, 10));
        request.setDescription("Ram Navmi.............. ");


        HolidayResponseDTO response = new HolidayResponseDTO();
        response.setId(3L);
        response.setHolidayName("Ram Navmi");
        request.setHolidayDate(LocalDate.of(2024, 4, 10));
        request.setDescription("Ram Navmi.............. ");

        when(holidayService.createHoliday(any(HolidayRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/holiday/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        verify(holidayService, times(1)).createHoliday(any(HolidayRequestDTO.class));
    }

    //============== GET MAPPING -> GET ALL HOLIDAY (TEST CASES) =======================

    @Test
    void getAllHoliday_ShouldReturnListOfHolidays_WhenHolidaysExist() {

        HolidayResponseDTO dto1 = new HolidayResponseDTO();
        dto1.setId(1L);
        dto1.setHolidayName("Diwali");
        dto1.setHolidayDate(LocalDate.of(2026, 11, 9));

        HolidayResponseDTO dto2 = new HolidayResponseDTO();
        dto2.setId(2L);
        dto2.setHolidayName("Holi");
        dto2.setHolidayDate(LocalDate.of(2026, 3, 4));

        List<HolidayResponseDTO> mockList = List.of(dto1, dto2);

        when(holidayService.getAllHolidays()).thenReturn(mockList);

        ResponseEntity<List<HolidayResponseDTO>> response = holidayController.getAllHoliday();


        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals("Diwali", response.getBody().get(0).getHolidayName());
    }

    @Test
    void getAllHoliday_ShouldReturnEmptyList_WhenNoHolidaysExist(){

        when(holidayService.getAllHolidays()).thenReturn(Collections.emptyList());

        ResponseEntity<List<HolidayResponseDTO>> response = holidayController.getAllHoliday();

        assertEquals(HttpStatus.OK , response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());

    }

    @Test
    void getAllHoliday_ShouldThrowException_WhenServiceFails() {

        when(holidayService.getAllHolidays()).thenThrow(new RuntimeException("DB Connection Failed"));

        assertThrows(RuntimeException.class, () -> holidayController.getAllHoliday());
    }

    @Test
    void getAllHoliday_ShouldCallServiceExactlyOnce() {

        when(holidayService.getAllHolidays()).thenReturn(Collections.emptyList());

        holidayController.getAllHoliday();

        verify(holidayService, times(1)).getAllHolidays();
    }

    //===================== GET MAPPING GetById (Test Cases) =========================
    @Test
    void getById_ValidId_Returns200WithDTO(){

        Long id = 1L;
        HolidayResponseDTO mockDTO = new HolidayResponseDTO();
        mockDTO.setId(1L);
        mockDTO.setHolidayName("MAHA SHIVRATRI");
        mockDTO.setHolidayDate(LocalDate.of(2026 , 2 , 15));

        when(holidayService.getById(id)).thenReturn(mockDTO);

        ResponseEntity<HolidayResponseDTO> response = holidayController.getById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("MAHA SHIVRATRI", response.getBody().getHolidayName());
        verify(holidayService, times(1)).getById(id);
    }

    @Test
    void getById_InvalidId_ThrowsNotFoundException() {

        Long id = 99L;
        when(holidayService.getById(id))
                .thenThrow(new ResourceNotFoundException("Holiday not found with id: " + id));

        assertThrows(ResourceNotFoundException.class, () -> holidayController.getById(id));
        verify(holidayService, times(1)).getById(id);
    }

    @Test
    void getById_ZeroId_ThrowsException() {

        Long id = 0L;
        when(holidayService.getById(id))
                .thenThrow(new IllegalArgumentException("ID must be positive"));

        assertThrows(IllegalArgumentException.class, () -> holidayController.getById(id));
    }

    @Test
    void getById_NegativeId_ThrowsException() {

        Long id = -1L;
        when(holidayService.getById(id))
                .thenThrow(new IllegalArgumentException("ID must be positive"));

        assertThrows(IllegalArgumentException.class, () -> holidayController.getById(id));
    }

    @Test
    void getById_ValidId_ResponseBodyNotNull() {
        Long id = 2L;
        HolidayResponseDTO mockDTO = new HolidayResponseDTO();
        mockDTO.setId(2L);
        mockDTO.setHolidayName("Holi");
        mockDTO.setHolidayDate(LocalDate.of(2026 , 3 , 4));

        when(holidayService.getById(id)).thenReturn(mockDTO);

        ResponseEntity<HolidayResponseDTO> response = holidayController.getById(id);

        assertNotNull(response.getBody());
        assertEquals(2L, response.getBody().getId());
    }

    @Test
    void getById_VerifyServiceCalledOnce() {
        Long id = 3L;
        when(holidayService.getById(id)).thenReturn(new HolidayResponseDTO());

        holidayController.getById(id);

        verify(holidayService, times(1)).getById(id);
        verifyNoMoreInteractions(holidayService);
    }

}


