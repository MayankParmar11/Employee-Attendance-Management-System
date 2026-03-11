package com.Employees.Employees.Holidays.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HolidayRequestDTO {

    @NotNull(message = "Holiday date is required")
    private LocalDate holidayDate;

    @NotBlank(message = "Holiday name is required")
    private String holidayName;

    @NotBlank(message = "Description must be Required")
    @Size(max = 200 , message = "Description must be 200 Characters! ")
    private String description;
}
