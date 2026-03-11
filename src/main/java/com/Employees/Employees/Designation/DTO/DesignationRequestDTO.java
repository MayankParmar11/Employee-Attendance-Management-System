package com.Employees.Employees.Designation.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DesignationRequestDTO {

    @NotBlank(message = "Designation name can not be empty!")
    @Size(max = 20 , message = "Designation name Maximum 20 character")
    private String name;


}
