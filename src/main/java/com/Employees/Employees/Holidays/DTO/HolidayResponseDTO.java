package com.Employees.Employees.Holidays.DTO;

import lombok.*;

import java.time.LocalDate;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HolidayResponseDTO {

    private Long id;

    private LocalDate holidayDate;

    private String holidayName;

    private String description;



}
