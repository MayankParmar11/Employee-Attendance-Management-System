package com.Employees.Employees.Holidays.Controller;

import com.Employees.Employees.Holidays.DTO.HolidayRequestDTO;
import com.Employees.Employees.Holidays.DTO.HolidayResponseDTO;
import com.Employees.Employees.Holidays.Entity.Holiday;
import com.Employees.Employees.Holidays.Service.HolidayService;
import com.Employees.Employees.Role.DTO.RoleResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/holiday")
public class HolidayController {

    private final HolidayService holidayService;

    public HolidayController(HolidayService holidayService) {
        this.holidayService = holidayService;
    }

    @PostMapping("create")
    public ResponseEntity<HolidayResponseDTO> CreateHoliday(@Valid @RequestBody HolidayRequestDTO request){

        HolidayResponseDTO response = holidayService.createHoliday(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("getAll")
    public ResponseEntity<List<HolidayResponseDTO>> getAllHoliday(){
        return ResponseEntity.ok(holidayService.getAllHolidays());
    }

    @GetMapping("{id}")
    public ResponseEntity<HolidayResponseDTO> getById(@PathVariable Long id){
        return ResponseEntity.ok(holidayService.getById(id));
    }

    @PutMapping("{id}")
    public ResponseEntity<HolidayResponseDTO>
    UpdateHoliday(@Valid @PathVariable Long id, @RequestBody HolidayRequestDTO request){
        return ResponseEntity.ok(holidayService.updateHoliday(id , request));
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        holidayService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
