package com.Employees.Employees.Designation.Service;

import com.Employees.Employees.Exception.ResourceNotFoundException;
import com.Employees.Employees.Designation.DTO.DesignationRequestDTO;
import com.Employees.Employees.Designation.DTO.DesignationResponseDTO;
import com.Employees.Employees.Designation.Entity.Designation;
import com.Employees.Employees.Designation.Repository.DesignationRepository;

import org.springframework.transaction.annotation.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DesignationService {

    private final DesignationRepository designation_Repository;

    private final ModelMapper modelMapper;

    public DesignationService(DesignationRepository designation_Repository, ModelMapper modelMapper) {
        this.designation_Repository = designation_Repository;
        this.modelMapper = modelMapper;
    }

    //Create Designation
   public DesignationResponseDTO CreateDesignation(DesignationRequestDTO dto){
        Designation designation = modelMapper.map(dto , Designation.class);

        Designation saved = designation_Repository.save(designation);

        return modelMapper.map(saved , DesignationResponseDTO.class);
   }

    @Transactional(readOnly = true)
    public List<DesignationResponseDTO> getAll(){

        List<Designation> designations = designation_Repository.findAll();
        List<DesignationResponseDTO> list = new ArrayList<>();

        for (Designation designation : designations){
            DesignationResponseDTO dto  = new DesignationResponseDTO();

            dto.setId(designation.getId());
            dto.setName(designation.getName());

            list.add(dto);
        }
        return list;
    }


    //GET By ID
    public DesignationResponseDTO getById(Long id){

        Designation designation ;

        Optional<Designation> optionalDesignation = designation_Repository.findById(id);

        if (optionalDesignation.isPresent()){
             designation = optionalDesignation.get();
         }else {
             throw new RuntimeException("Designation Not Found With id: " + id);
         }


        DesignationResponseDTO dto = new DesignationResponseDTO();
        dto.setId(designation.getId());
        dto.setName(designation.getName());

        return dto;
    }


    public DesignationResponseDTO updateDesignation(Long id, DesignationRequestDTO dto) {
        Designation designation ;


        Optional<Designation> optionalDesignation = designation_Repository.findById(id);
        if (optionalDesignation.isPresent()) {
            designation = optionalDesignation.get();
        } else {
            throw new ResourceNotFoundException("Designation Not Found with id: " + id);
        }

        designation.setName(dto.getName());

        Designation updated = designation_Repository.save(designation);

        DesignationResponseDTO responseDTO = modelMapper.map(updated, DesignationResponseDTO.class);

        return responseDTO;
    }

    public void delete(Long id){

        Optional<Designation> optionalDesignation = designation_Repository.findById(id);

        if (optionalDesignation.isPresent()) {

           Designation designation = optionalDesignation.get();
           designation_Repository.delete(designation);

        } else {
            throw new ResourceNotFoundException("Designation Not Found with id: " + id);
        }
    }


}
