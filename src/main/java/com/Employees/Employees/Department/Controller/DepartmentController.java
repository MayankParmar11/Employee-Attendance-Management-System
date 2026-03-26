package com.Employees.Employees.Department.Controller;

import com.Employees.Employees.Department.DTO.DepartmentRequestDTO;
import com.Employees.Employees.Department.DTO.DepartmentResponseDTO;
import com.Employees.Employees.Department.Service.DepartmentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("department")
@Validated
public class DepartmentController {

    public final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    //CREATE DEPARTMENT
    @PostMapping("create")
    public ResponseEntity<DepartmentResponseDTO>
        CreateDepartment(@Valid @RequestBody DepartmentRequestDTO request){

        DepartmentResponseDTO response = departmentService.CreateDepartment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    //GET ALL DEPARTMENT
    @GetMapping("getAll")
    public ResponseEntity<List<DepartmentResponseDTO>> getAllDepartment(){

        return ResponseEntity.ok(departmentService.getAllDepartment());
    }

    //GET BY ID
    @GetMapping("{id}")
    public ResponseEntity<DepartmentResponseDTO> getDEPbyId(@Valid @PathVariable Long id){
        return ResponseEntity.ok(departmentService.getDepartmentById(id));
    }

    //UPDATE DEPARTMENT
    @PutMapping("{id}")
    public ResponseEntity<DepartmentResponseDTO>
        UpdateDepartment(@Valid @PathVariable @Min(1) Long id , @Valid @RequestBody DepartmentRequestDTO request){

        return ResponseEntity.ok(departmentService.UpdateDepartment(id, request));
    }

    //DELETE DEPARTMENT
    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteDepartment(@Valid @PathVariable @Min(1) Long id){

        departmentService.deleteDepartment(id);
        return ResponseEntity.noContent().build();
    }
}
