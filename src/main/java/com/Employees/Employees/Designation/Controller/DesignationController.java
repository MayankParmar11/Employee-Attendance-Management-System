package com.Employees.Employees.Designation.Controller;

import com.Employees.Employees.Designation.DTO.DesignationRequestDTO;
import com.Employees.Employees.Designation.DTO.DesignationResponseDTO;
import com.Employees.Employees.Designation.Service.DesignationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/designation")
public class DesignationController {

    public final DesignationService designationService;

    public DesignationController(DesignationService designationService) {
        this.designationService = designationService;
    }

    //CREATE Designation
    @PostMapping("/create")
    public ResponseEntity<DesignationResponseDTO> CreateDesignation
        (@Valid @RequestBody DesignationRequestDTO request){

        DesignationResponseDTO response = designationService.CreateDesignation(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    //GET ALL Designation
    @GetMapping("/getAll")
    public ResponseEntity<List<DesignationResponseDTO>> getAllDesignation(){
        return ResponseEntity.ok(designationService.getAll());
    }

    //GET By ID
    @GetMapping("/{id}")
    public ResponseEntity<DesignationResponseDTO> getDesignationById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                designationService.getById(id)
        );
    }

    //UPDATE Designation
    @PutMapping("/{id}")
    public ResponseEntity<DesignationResponseDTO>
        UpdateDesignation(@Valid @PathVariable Long id , @Valid @RequestBody DesignationRequestDTO request){

        return ResponseEntity.ok(designationService.updateDesignation(id, request));
    }

    //DELETE Designation
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDesignation(@PathVariable Long id){
        designationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
