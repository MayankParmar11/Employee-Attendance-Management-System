package com.Employees.Employees.Role.Service;

import com.Employees.Employees.Exception.ResourceNotFoundException;
import com.Employees.Employees.Role.DTO.RoleRequestDTO;
import com.Employees.Employees.Role.DTO.RoleResponseDTO;
import com.Employees.Employees.Role.Entity.Role;
import com.Employees.Employees.Designation.Repository.DesignationRepository;
import com.Employees.Employees.Role.Repository.RoleRepository;
import org.modelmapper.ModelMapper;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class RoleService {

    private final RoleRepository roleRepository;
    private final ModelMapper modelMapper;
    private final DesignationRepository designationRepository;

    public RoleService(RoleRepository roleRepository, ModelMapper modelMapper, DesignationRepository designationRepository) {
        this.roleRepository = roleRepository;
        this.modelMapper = modelMapper;
        this.designationRepository = designationRepository;
    }


    //CREATE Role
    public RoleResponseDTO CreateRole(RoleRequestDTO dto){
        Role role = modelMapper.map(dto , Role.class);

        Role save = roleRepository.save(role);

        return modelMapper.map(save , RoleResponseDTO.class);
    }


    //GET ALL Role
    @Transactional(readOnly = true)
    public List<RoleResponseDTO> getAll() {

        List<Role> roles = roleRepository.findAll();

        List<RoleResponseDTO> dtoList = new ArrayList<>();

        for (Role role : roles) {

            RoleResponseDTO dto = new RoleResponseDTO();

            dto.setId(role.getId());
            dto.setName(role.getName());

            dtoList.add(dto);
        }

        return dtoList;
    }


    @Transactional(readOnly = true)
    public RoleResponseDTO getById(Long id) {

        Optional<Role> optionalRole = roleRepository.findById(id);

        if (optionalRole.isPresent()) {

            Role role = optionalRole.get();

            RoleResponseDTO dto = new RoleResponseDTO();
            dto.setId(role.getId());
            dto.setName(role.getName());

            return dto;

        } else {
            throw new ResourceNotFoundException("Role not found with id: " + id);
        }
    }

    //UPDATE Role
    public RoleResponseDTO UpdateRole(Long id , RoleRequestDTO dto){
        Role role = roleRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role Not Found With Id: " + id));

        role.setName(dto.getName());

        Role update = roleRepository.save(role);

        return modelMapper.map(update , RoleResponseDTO.class);
    }

    public void delete(Long id){

        Optional<Role> optionalRole = roleRepository.findById(id);

        if (optionalRole.isPresent()) {

            Role role = optionalRole.get();
            roleRepository.delete(role);

        } else {
            throw new ResourceNotFoundException("Role Not Found With Id: " + id);
        }
    }


}
