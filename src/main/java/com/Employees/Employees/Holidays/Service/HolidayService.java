package com.Employees.Employees.Holidays.Service;

import com.Employees.Employees.Exception.ResourceNotFoundException;
import com.Employees.Employees.Holidays.DTO.HolidayRequestDTO;
import com.Employees.Employees.Holidays.DTO.HolidayResponseDTO;
import com.Employees.Employees.Holidays.Entity.Holiday;
import com.Employees.Employees.Holidays.Repository.HolidayRepository;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class HolidayService {

    private final HolidayRepository holidayRepository;
    private final ModelMapper modelMapper;

    public HolidayService(HolidayRepository holidayRepository, ModelMapper modelMapper) {
        this.holidayRepository = holidayRepository;
        this.modelMapper = modelMapper;
    }

    //CREATE HOLIDAY
    public HolidayResponseDTO createHoliday(HolidayRequestDTO dto){


        if (holidayRepository.existsByHolidayDate(dto.getHolidayDate())) {
            throw new RuntimeException("Holiday already exists on this date");
        }

        Holiday holiday= modelMapper.map(dto, Holiday.class);

        Holiday saved = holidayRepository.save(holiday);

        return modelMapper.map(saved, HolidayResponseDTO.class);

    }

    //GET ALL
    public List<HolidayResponseDTO> getAllHolidays(){

        List<Holiday> holidays = holidayRepository.findAll();

        List<HolidayResponseDTO> dtoList = new ArrayList<>();

        for (Holiday holiday : holidays){
            HolidayResponseDTO dto = new HolidayResponseDTO();

            dto.setId(holiday.getId());
            dto.setHolidayDate(holiday.getHolidayDate());
            dto.setHolidayName(holiday.getHolidayName());
            dto.setDescription(holiday.getDescription());

            dtoList.add(dto);
        }

        return dtoList;
    }


    //GET BY ID
    public HolidayResponseDTO getById(Long id){

        Optional<Holiday> optionalHoliday = holidayRepository.findById(id);

        if (optionalHoliday.isPresent()){
            Holiday holiday = optionalHoliday.get();

            HolidayResponseDTO dto = new HolidayResponseDTO();

            dto.setId(holiday.getId());
            dto.setHolidayDate(holiday.getHolidayDate());
            dto.setHolidayName(holiday.getHolidayName());
            dto.setDescription(holiday.getDescription());

            return dto;

        }else {
            throw  new ResourceNotFoundException("Holiday Not Found with id: " + id);
        }
    }

    //UPDATE HOLIDAY
    public HolidayResponseDTO updateHoliday(Long id, HolidayRequestDTO dto){

        Holiday holiday = holidayRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Holiday Not Found with Id: " + id));

        if (dto.getHolidayDate() != null) {
            holiday.setHolidayDate(dto.getHolidayDate());
        }
        if (dto.getHolidayName() != null) {
            holiday.setHolidayName(dto.getHolidayName());
        }
        if (dto.getDescription() != null) {
            holiday.setDescription(dto.getDescription());
        }

        Holiday update = holidayRepository.save(holiday);

        return  modelMapper.map(update , HolidayResponseDTO.class);
    }

    public void delete(Long id){
        Optional<Holiday> optionalHoliday = holidayRepository.findById(id);

        if (optionalHoliday.isPresent()){
            Holiday holiday = optionalHoliday.get();
            holidayRepository.delete(holiday);
        }else {
            throw new ResourceNotFoundException("Holiday Not Found With id: " + id);
        }
    }


    public Optional<Holiday> getHolidayByDate(LocalDate date){
        return holidayRepository.findByHolidayDate(date);
    }
}
