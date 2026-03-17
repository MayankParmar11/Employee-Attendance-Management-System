package com.Employees.Employees.Holiday;

import com.Employees.Employees.Exception.ResourceNotFoundException;
import com.Employees.Employees.Holidays.DTO.HolidayRequestDTO;
import com.Employees.Employees.Holidays.DTO.HolidayResponseDTO;
import com.Employees.Employees.Holidays.Entity.Holiday;
import com.Employees.Employees.Holidays.Repository.HolidayRepository;
import com.Employees.Employees.Holidays.Service.HolidayService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HolidayServiceTest {

        @Mock
        private HolidayRepository holidayRepository;

        @Mock
        private ModelMapper modelMapper;

        @InjectMocks
        private HolidayService holidayService;

    @Test
    void testCreateHoliday_Success() {

        HolidayRequestDTO dto = new HolidayRequestDTO();
        dto.setHolidayDate(LocalDate.of(2026, 1, 26));
        dto.setHolidayName("Republic Day");

        Holiday holidayEntity = new Holiday();
        Holiday savedHoliday = new Holiday();
        HolidayResponseDTO responseDTO = new HolidayResponseDTO();

        when(holidayRepository.existsByHolidayDate(dto.getHolidayDate())).thenReturn(false);
        when(modelMapper.map(dto, Holiday.class)).thenReturn(holidayEntity);
        when(holidayRepository.save(holidayEntity)).thenReturn(savedHoliday);
        when(modelMapper.map(savedHoliday, HolidayResponseDTO.class)).thenReturn(responseDTO);

        HolidayResponseDTO result = holidayService.createHoliday(dto);

        assertNotNull(result);
        verify(holidayRepository, times(1)).save(holidayEntity);
    }

    @Test
    void testGetAllHolidays_Success() {

        Holiday holiday1 = new Holiday();
        holiday1.setId(1L);
        holiday1.setHolidayName("Diwali");
        holiday1.setHolidayDate(LocalDate.of(2025, 11, 1));
        holiday1.setDescription("Festival of Lights");

        Holiday holiday2 = new Holiday();
        holiday2.setId(2L);
        holiday2.setHolidayName("Holi");
        holiday2.setHolidayDate(LocalDate.of(2025, 3, 14));
        holiday2.setDescription("Festival of Colors");

        List<Holiday> mockHolidayList = Arrays.asList(holiday1, holiday2);

        when(holidayRepository.findAll()).thenReturn(mockHolidayList);

        List<HolidayResponseDTO> result = holidayService.getAllHolidays();

        assertNotNull(result);
        assertEquals(2, result.size());

        assertEquals("Diwali", result.getFirst().getHolidayName());
        assertEquals("Festival of Lights", result.getFirst().getDescription());
        assertEquals(LocalDate.of(2025, 11, 1), result.getFirst().getHolidayDate());

        verify(holidayRepository, times(1)).findAll();
    }

    @Test
    void testGetAllHolidays_EmptyList() {

        when(holidayRepository.findAll()).thenReturn(Collections.emptyList());

        List<HolidayResponseDTO> result = holidayService.getAllHolidays();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(holidayRepository, times(1)).findAll();
    }


    @Test
    void getById_WhenHolidayExists_ShouldReturnDTO(){

        Long id = 1L;

        Holiday holiday = new Holiday();
        holiday.setId(1L);
        holiday.setHolidayDate( LocalDate.of(2025, 1, 1));
        holiday.setHolidayName("New Year");
        holiday.setDescription(    "New Year Celebration");


        when(holidayRepository.findById(1L)).thenReturn(Optional.of(holiday));

        HolidayResponseDTO result = holidayService.getById(id);

        assertNotNull(result);
        assertEquals(1L , result.getId());
        assertEquals("New Year" , result.getHolidayName());
        assertEquals(LocalDate.of(2025 , 1 ,1 ), result.getHolidayDate());
        assertEquals("New Year Celebration" , result.getDescription());

    }

    @Test
    void getById_WhenHolidayNotFound_ShouldThrowException(){

        when(holidayRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> holidayService.getById(99L));

    }

    //   UPDATE HOLIDAY TEST
    //TEST-1 ALL FIELDS UPDATE
    @Test
    void updateHoliday_allFieldsUpdate(){

        Long id = 1L;

        // REQUEST DTO - USER ALL FIELDS SENDS
        HolidayRequestDTO request = new HolidayRequestDTO();
        request.setHolidayDate(LocalDate.of(2026 , 11 , 9));
        request.setHolidayName("Diwali");
        request.setDescription("Festival of Lights");

        //OLD RECORD IS EXIST IN DB
        Holiday existingholiday = new Holiday();
        existingholiday.setId(1L);
        existingholiday.setHolidayName("Old Diwali");
        existingholiday.setHolidayDate(LocalDate.of(2025 , 10 , 24));
        existingholiday.setDescription("Old Description");

        //AFTER SAVE UPDATE RECORD
        Holiday updateHoliday = new Holiday();
        updateHoliday.setHolidayDate(LocalDate.of(2026 , 11 , 9));
        updateHoliday.setHolidayName("Diwali");
        updateHoliday.setDescription("Festival of Lights");

        //EXPECTED RESPONSE DTO
        HolidayResponseDTO expectedDTO = new HolidayResponseDTO();
        expectedDTO.setHolidayDate(LocalDate.of(2026 , 11 , 9));
        expectedDTO.setHolidayName("Diwali");
        expectedDTO.setDescription("Festival of Lights");

        //SET MOCK BEHAVIOUR
        when(holidayRepository.findById(id)).thenReturn(Optional.of(existingholiday));
        // When findById(1L) is called, return existingHoliday

        when(holidayRepository.save(existingholiday)).thenReturn(updateHoliday);
        // when save() is called , return updateHoliday

        when(modelMapper.map(updateHoliday , HolidayResponseDTO.class)).thenReturn(expectedDTO);
        // when map() is called , return expectedDTO

        HolidayResponseDTO result = holidayService.updateHoliday(id, request);

        assertNotNull(result);
        assertEquals("Diwali" , result.getHolidayName());
        assertEquals(LocalDate.of(2026 , 11, 9) , result.getHolidayDate());
        assertEquals("Festival of Lights" , result.getDescription());

        verify(holidayRepository , times(1)).findById(1L);
        verify(holidayRepository , times(1)).save(existingholiday);

    }

    //TEST-2 PARTIAL UPDATE (GAVE ONLY 1 FIELD)
    @Test
    void updateHoliday_ShouldUpdateOnlyName_WhenOnlyNameProvided() {

        Long id = 1L;

        //USER ONLY NAME SEND, OTHER NULL
        HolidayRequestDTO requestDTO = new HolidayRequestDTO();
        requestDTO.setHolidayName("New Diwali Name");
        requestDTO.setHolidayDate(null);        // NULL IS NOT UPDATE
        requestDTO.setDescription(null);        // NULL IS NOT UPDATE

        // OLD RECORD IN DB
        Holiday existingHoliday = new Holiday();
        existingHoliday.setId(1L);
        existingHoliday.setHolidayDate(LocalDate.of(2025, 10, 24));
        existingHoliday.setHolidayName("Old Name");
        existingHoliday.setDescription("Old Description");

        Holiday savedHoliday = new Holiday();
        savedHoliday.setId(1L);
        savedHoliday.setHolidayDate(LocalDate.of(2025, 10, 24));
        savedHoliday.setHolidayName("New Diwali Name");
        savedHoliday.setDescription("Old Description");

        HolidayResponseDTO expectedDTO = new HolidayResponseDTO();
        expectedDTO.setHolidayName("New Diwali Name");
        expectedDTO.setHolidayDate(LocalDate.of(2025, 10, 24));
        expectedDTO.setDescription("Old Description");

        when(holidayRepository.findById(id)).thenReturn(Optional.of(existingHoliday));

        when(holidayRepository.save(existingHoliday)).thenReturn(savedHoliday);

        when(modelMapper.map(savedHoliday, HolidayResponseDTO.class)).thenReturn(expectedDTO);


        HolidayResponseDTO result = holidayService.updateHoliday(id, requestDTO);

        assertEquals("New Diwali Name", result.getHolidayName());
        // IS NAME UPDATE?

        assertEquals(LocalDate.of(2025, 10, 24), result.getHolidayDate());
        //DATE REMAINS OLD? (IF IT WAS NULL)

        assertEquals("Old Description", result.getDescription());
        // DESCRIPTION REMAINS OLD? (ID IT WAS NULL)

        verify(holidayRepository, times(1)).save(existingHoliday);
    }

    //TEST-3 ALL FIELD NULL (NOTHING UPDATE)
    @Test
    void updateHoliday_ShouldNotUpdateAnyField_WhenAllFieldsNull() {

        Long id = 1L;

        // USER SEND BLANK DTO - ALL NULL
        HolidayRequestDTO requestDTO = new HolidayRequestDTO();
        // setHolidayDate() NO
        // setHolidayName() NO
        // setDescription() NO

        Holiday existingHoliday = new Holiday();
        existingHoliday.setId(1L);
        existingHoliday.setHolidayDate(LocalDate.of(2025, 10, 24));
        existingHoliday.setHolidayName("Diwali");
        existingHoliday.setDescription("Festival");

        //AFTER SAVE RETURN SAME RECORD
        HolidayResponseDTO expectedDTO = new HolidayResponseDTO();
        expectedDTO.setHolidayDate(LocalDate.of(2025, 10, 24));
        expectedDTO.setHolidayName("Diwali");
        expectedDTO.setDescription("Festival");

        when(holidayRepository.findById(id)).thenReturn(Optional.of(existingHoliday));

        when(holidayRepository.save(existingHoliday)).thenReturn(existingHoliday);

        when(modelMapper.map(existingHoliday, HolidayResponseDTO.class)).thenReturn(expectedDTO);


        HolidayResponseDTO result = holidayService.updateHoliday(id, requestDTO);

        assertEquals("Diwali", result.getHolidayName());
        assertEquals(LocalDate.of(2025, 10, 24), result.getHolidayDate());
        assertEquals("Festival", result.getDescription());

        verify(holidayRepository, times(1)).save(existingHoliday);
    }

    // TEST-4 ID NOT FIND (EXCEPTION)
    @Test
    void updateHoliday_ShouldThrowException_WhenHolidayNotFound() {

        Long id = 99L; // NOT IN DB

        HolidayRequestDTO requestDTO = new HolidayRequestDTO();
        requestDTO.setHolidayName("Diwali");

        // findById empty return
        when(holidayRepository.findById(id))
                .thenReturn(Optional.empty());


        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> holidayService.updateHoliday(id, requestDTO)
        );

        assertEquals("Holiday Not Found with Id: 99", ex.getMessage());
        //IS EXCEPTION MESSAGE TRUE?

        verify(holidayRepository, never()).save(any());
    }

    @Test
    void delete_ShouldDeleteHoliday_WhenHolidayExists(){

        Long id = 1L;
        Holiday holiday = new Holiday();
        holiday.setId(id);

        when(holidayRepository.findById(id)).thenReturn(Optional.of(holiday));

        holidayService.delete(id);

        verify(holidayRepository , times(1)).findById(id);
        verify(holidayRepository , times(1)).delete(holiday);
    }

    @Test
    void delete_ShouldThrowResourceNotFoundException_WhenHolidayNotFound(){

        Long id = 99L;

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> holidayService.delete(id)
        );

        assertEquals("Holiday Not Found With id: " + id, exception.getMessage());
        verify(holidayRepository, times(1)).findById(id);
        verify(holidayRepository, never()).delete(any());

    }

    @Test
    void delete_ShouldNotCallDelete_WhenHolidayNotFound(){
        Long id = 5L;

        when(holidayRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> holidayService.delete(id));

        verify(holidayRepository, never()).delete(any(Holiday.class));
    }


    @Test
    void delete_ShouldThrowException_WhenIdIsNull() {
        when(holidayRepository.findById(null)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> holidayService.delete(null));

        verify(holidayRepository, never()).delete(any());
    }
}


