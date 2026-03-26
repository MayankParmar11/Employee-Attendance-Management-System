package com.Employees.Employees.Department.Service;

import com.Employees.Employees.Department.DTO.DepartmentRequestDTO;
import com.Employees.Employees.Department.DTO.DepartmentResponseDTO;
import com.Employees.Employees.Department.Entity.Department;
import com.Employees.Employees.Department.Repository.DepartmentRepository;
import com.Employees.Employees.Exception.ResourceNotFoundException;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DepartmentServiceImp implements DepartmentService{

    private final DepartmentRepository departmentRepository;

    private final ModelMapper modelMapper;

    public DepartmentServiceImp(DepartmentRepository departmentRepository, ModelMapper modelMapper) {
        this.departmentRepository = departmentRepository;
        this.modelMapper = modelMapper;
    }

    //CREATE
    @Override
    public DepartmentResponseDTO CreateDepartment(DepartmentRequestDTO dto) {

        if (dto == null) {
            throw new IllegalArgumentException("Department DTO cannot be null");
        }

        Department department = modelMapper.map(dto, Department.class);

        Department saved = departmentRepository.save(department);

        return modelMapper.map(saved, DepartmentResponseDTO.class);
    }


    @Override
    public List<DepartmentResponseDTO> getAllDepartment(){
        List<Department> departments = departmentRepository.findAll();
        List<DepartmentResponseDTO> dtolist = new ArrayList<>();

        for (Department department : departments){
            DepartmentResponseDTO dto = new DepartmentResponseDTO();

            dto.setId(department.getId());
            dto.setName(department.getName());

            dtolist.add(dto);
        }
        return dtolist;
    }

    //GET BY ID
    @Override
    public DepartmentResponseDTO getDepartmentById(Long id){
        Department department = null;

        Optional<Department> optionalDepartment = departmentRepository.findById(id);

        if (optionalDepartment.isPresent()){
            department = optionalDepartment.get();
        }else {
            throw new ResourceNotFoundException("Department Not Found with Id: " + id);
        }
        return modelMapper.map(department , DepartmentResponseDTO.class);
    }

    @Override
    public DepartmentResponseDTO UpdateDepartment(Long id, DepartmentRequestDTO dto) {
        Department department = null;
        Optional<Department> optionalDepartment = departmentRepository.findById(id);

        if (optionalDepartment.isPresent()){
            department = optionalDepartment.get();

        }else {
            throw new ResourceNotFoundException("Department Not Found With Id: " + id);
        }

        department.setName(dto.getName());
        department.setDescription(dto.getDescription());

        Department update = departmentRepository.save(department);

        return modelMapper.map(update , DepartmentResponseDTO.class);
    }

    @Override
    public void deleteDepartment(Long id) {
        Department department ;
        Optional<Department> optionalDepartment = departmentRepository.findById(id);

        if (optionalDepartment.isPresent()){
            department = optionalDepartment.get();

        }else {
            throw new ResourceNotFoundException("Department Not Found With Id: " + id);
        }

        departmentRepository.delete(department);
    }




}
