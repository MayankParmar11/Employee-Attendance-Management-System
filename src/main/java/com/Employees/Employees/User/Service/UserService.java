package com.Employees.Employees.User.Service;


import com.Employees.Employees.User.DTO.UserCreateDTO;
import com.Employees.Employees.User.DTO.UserResponseDTO;
import com.Employees.Employees.User.DTO.UserUpdateDTO;
import com.Employees.Employees.Designation.Entity.Designation;
import com.Employees.Employees.Role.Entity.Role;
import com.Employees.Employees.User.Entity.User;
import com.Employees.Employees.Designation.Repository.DesignationRepository;
import com.Employees.Employees.User.Repository.UserRepository;
import com.Employees.Employees.Role.Repository.RoleRepository;
//import jdk.internal.classfile.ClassModel;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService  {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private DesignationRepository designationRepository;

    @Autowired
    private ModelMapper modelMapper;

    // CREATE EMPLOYEE
    public UserResponseDTO createUser(UserCreateDTO userDTO) {
        // Role ID validation
        if (userDTO.getRoleId() == null) {
            throw new RuntimeException("Role ID cannot be null");
        }

        // Designation ID validation - ADD THIS
        if (userDTO.getDesignationId() == null) {
            throw new RuntimeException("Designation ID cannot be null");
        }

        // Role find
        Role role = roleRepository.findById(userDTO.getRoleId())
                .orElseThrow(() -> new RuntimeException(
                        "Role not found with id: " + userDTO.getRoleId()));

        Designation designation ;

        Optional<Designation> optionalDesignation =
                designationRepository.findById(userDTO.getDesignationId());

        if (optionalDesignation.isPresent()) {
            designation = optionalDesignation.get();
        } else {
            throw new RuntimeException("Designation Not Found with id: " + userDTO.getDesignationId());
        }



        // DTO TO Entity convert
        User user = modelMapper.map(userDTO, User.class);

        user.setRole(role);
        user.setDesignation(designation);

        // in Database save
        User saved = userRepository.save(user);

        // Entity TO Response DTO convert
        UserResponseDTO response = modelMapper.map(saved, UserResponseDTO.class);
        response.setId(saved.getId());
        response.setName(saved.getName());
        response.setRoleId(saved.getRole().getId());
        if (saved.getDesignation() != null) {
            response.setDesignation(saved.getDesignation().getName());
        }

        return response;
    }

    // GET ALL EMPLOYEES
    public List<User> getAllUser() {
        return userRepository.findAll();
    }

    public User getUserById(Long id){

        Optional<User> optionalUser = userRepository.findById(id);

        if (optionalUser.isPresent()){
            return optionalUser.get();
        }else {
            throw new RuntimeException("User Not found with id : " + id);
        }
    }

    // UPDATE EMPLOYEE
    public UserResponseDTO Updateuser(Long id, UserUpdateDTO dto) {

        User user ;
        Optional<User> optionalUser = userRepository.findById(id);

        if (optionalUser.isPresent()){
            user = optionalUser.get();
        } else {
            throw  new RuntimeException("User Not Found with id: " + id);
        }

        // Name update
        if (dto.getName() != null) {
            user.setName(dto.getName());
        }

        // Salary update
        if (dto.getSalary() != null) {
            user.setSalary(dto.getSalary());
        }

        // Department update
        if (dto.getDepartment() != null) {
            user.setDepartment(dto.getDepartment());
        }

        if (dto.getRoleId() != null) {

            Optional<Role> optionalRole = roleRepository.findById(dto.getRoleId());

            if (optionalRole.isPresent()){
                user.setRole(optionalRole.get());
            }else {
                throw new RuntimeException("Role Not Found With id: " + dto.getRoleId());
            }
        }

        // Updated employee save
        User updated = userRepository.save(user);

        // Response DTO માં convert
        UserResponseDTO response = modelMapper.map(updated, UserResponseDTO.class);

        // Role ID set
        if (updated.getRole() != null) {
            response.setRoleId(updated.getRole().getId());
        } else {
            response.setRoleId(null);
        }

        return response;
    }

    public void deleteUser(Long id) {

        Optional<User> optionalUser = userRepository.findById(id);

        if (optionalUser.isPresent()) {

            User user = optionalUser.get();
            userRepository.delete(user);

        } else {
            throw new RuntimeException("User Not Found with id: " + id);
        }
    }

}