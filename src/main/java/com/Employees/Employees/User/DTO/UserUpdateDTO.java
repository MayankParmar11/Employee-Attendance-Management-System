package com.Employees.Employees.User.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDTO {

    @NotBlank(message = "Name is Required")
    private String name;

   @NotBlank(message = "Salary is Required")
    private Double salary;

    private String department;

    private Long RoleId;

}
