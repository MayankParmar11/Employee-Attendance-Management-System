package com.Employees.Employees.Department.DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DepartmentRequestDTO {

    @NotNull
    @NotBlank(message = "Name is Required")
    private String name;

    @NotBlank(message = "Description must be Required")
    @Size(max = 200 , message = "Description must be 200 Characters! ")
    private String description;
}
