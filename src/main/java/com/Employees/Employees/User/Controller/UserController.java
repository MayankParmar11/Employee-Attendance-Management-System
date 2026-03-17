package com.Employees.Employees.User.Controller;


import com.Employees.Employees.User.DTO.UserCreateDTO;
import com.Employees.Employees.User.DTO.UserResponseDTO;
import com.Employees.Employees.User.DTO.UserUpdateDTO;
//import com.Employees.Employees.Entity.Employee;
import com.Employees.Employees.User.Entity.User;
import com.Employees.Employees.User.Service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService employeeService) {
        this.userService = employeeService;
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<User>> getAllUser() {
        List<User> users = userService.getAllUser();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@Valid @PathVariable @Min(1) Long id)
    {
        User employee = userService.getUserById(id);
        return ResponseEntity.ok(employee);
    }


    @PostMapping("/create")
    public UserResponseDTO createUser(
          @Valid @RequestBody UserCreateDTO dto) {
        return userService.createUser(dto);
    }

    @PutMapping("/{id}")
    public UserResponseDTO Updateuser(@Valid @PathVariable Long id , @RequestBody UserUpdateDTO dto){
        return userService.Updateuser(id , dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteuser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("Employee Deleted SuccessFully");
    }
}
