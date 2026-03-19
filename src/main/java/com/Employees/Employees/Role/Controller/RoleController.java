package com.Employees.Employees.Role.Controller;

import com.Employees.Employees.Role.DTO.RoleRequestDTO;
import com.Employees.Employees.Role.DTO.RoleResponseDTO;
import com.Employees.Employees.Role.Service.RoleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/roles")
public class RoleController {

    public final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    //CREATE ROLE
    @PostMapping("/{Create}")
    public ResponseEntity<RoleResponseDTO> CreateRole(@Valid @RequestBody RoleRequestDTO request){

        RoleResponseDTO response = roleService.CreateRole(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    //GET ALL ROLE
    @GetMapping("/getAll")
    public ResponseEntity<List<RoleResponseDTO>> getAllRole(){
        return ResponseEntity.ok(roleService.getAll());
    }

    //GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<RoleResponseDTO> getRoleById(@PathVariable Long id){
        return ResponseEntity.ok(roleService.getById(id));
    }

    //UPDATE ROLE
    @PutMapping("/{id}")
    public ResponseEntity<RoleResponseDTO>
        UpdateRole(@Valid @PathVariable Long id , @Valid @RequestBody RoleRequestDTO request){

        return ResponseEntity.ok(roleService.UpdateRole(id , request));
    }

    //DELETE ROLE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRole(@PathVariable Long id){
        roleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
