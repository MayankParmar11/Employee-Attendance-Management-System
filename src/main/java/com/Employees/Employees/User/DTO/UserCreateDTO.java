package com.Employees.Employees.User.DTO;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserCreateDTO {

    @NotBlank(message = "Name is Required")
    @Size(min = 3 , max = 20 , message = "Name must be 3-20 Characters")
    private String name;

    @Email(message = "Invalid Email")
    @NotBlank(message = "Email is Required")
    @Pattern(
            regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$",
            message = "Enter valid email address"
    )
    private String email;

    @NotNull(message = "Salary is Required")
    @Positive(message ="Salary Must be grater than 0")
    @Digits(integer = 7 , fraction = 2)
    private double salary;

    @NotBlank(message = "Department name is Required")
    @Size(min = 2 , max = 50 , message = "Department must be 2-50 character")
    private String department;

    @NotNull(message = "Role is Required")
    @Positive(message = "Role Id must be Required")
    private Long roleId;

    @NotNull
    private Long designationId;

}
