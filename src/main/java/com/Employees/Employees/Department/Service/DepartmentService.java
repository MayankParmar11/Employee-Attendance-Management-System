package com.Employees.Employees.Department.Service;

import com.Employees.Employees.Department.DTO.DepartmentRequestDTO;
import com.Employees.Employees.Department.DTO.DepartmentResponseDTO;

import java.util.List;

public interface DepartmentService {

    DepartmentResponseDTO CreateDepartment(DepartmentRequestDTO dto);

    List<DepartmentResponseDTO> getAllDepartment();

    DepartmentResponseDTO getDepartmentById(Long id);

    DepartmentResponseDTO UpdateDepartment(Long id , DepartmentRequestDTO request);

    void deleteDepartment(Long id);

}
