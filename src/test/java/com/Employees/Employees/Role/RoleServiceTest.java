package com.Employees.Employees.Role;

import com.Employees.Employees.Exception.ResourceNotFoundException;
import com.Employees.Employees.Role.DTO.RoleRequestDTO;
import com.Employees.Employees.Role.DTO.RoleResponseDTO;
import com.Employees.Employees.Role.Entity.Role;
import com.Employees.Employees.Role.Repository.RoleRepository;
import com.Employees.Employees.Role.Service.RoleService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RoleServiceTest {

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private RoleService roleService;

    //========================= CREATE ROLE TEST ===================================
    @Test
    void createRole_ShouldReturnRoleResponseDTO_WhenValidDTOProvided() {
        // Arrange
        RoleRequestDTO requestDTO = new RoleRequestDTO();
        requestDTO.setName("ADMIN");

        Role role = new Role();
        role.setName("ADMIN");

        Role savedRole = new Role();
        savedRole.setId(1L);
        savedRole.setName("ADMIN");

        RoleResponseDTO expectedResponse = new RoleResponseDTO();
        expectedResponse.setId(1L);
        expectedResponse.setName("ADMIN");

        when(modelMapper.map(requestDTO, Role.class)).thenReturn(role);
        when(roleRepository.save(role)).thenReturn(savedRole);
        when(modelMapper.map(savedRole, RoleResponseDTO.class)).thenReturn(expectedResponse);

        // Act
        RoleResponseDTO result = roleService.CreateRole(requestDTO);

        // Assert
        assertNotNull(result);
        assertEquals("ADMIN", result.getName());
        assertEquals(1L, result.getId());
    }

    //save should be called only once.
    @Test
    void createRole_ShouldCallRepositorySaveOnce() {
        RoleRequestDTO requestDTO = new RoleRequestDTO();
        Role role = new Role();
        Role savedRole = new Role();
        RoleResponseDTO responseDTO = new RoleResponseDTO();

        when(modelMapper.map(requestDTO, Role.class)).thenReturn(role);
        when(roleRepository.save(role)).thenReturn(savedRole);
        when(modelMapper.map(savedRole, RoleResponseDTO.class)).thenReturn(responseDTO);

        roleService.CreateRole(requestDTO);

        verify(roleRepository, times(1)).save(role);
    }

    @Test
    void createRole_ShouldThrowException_WhenDTOIsNull() {
        when(modelMapper.map(null, Role.class)).thenThrow(new IllegalArgumentException("DTO cannot be null"));

        try {
            roleService.CreateRole(null);
            fail("Expected IllegalArgumentException to be thrown");

        } catch (IllegalArgumentException e) {
            assertEquals("DTO cannot be null", e.getMessage());
        }

    }

    @Test
    void createRole_ShouldThrowException_WhenRepositoryFails() {
        RoleRequestDTO requestDTO = new RoleRequestDTO();
        Role role = new Role();

        when(modelMapper.map(requestDTO, Role.class)).thenReturn(role);
        when(roleRepository.save(role)).thenThrow(new RuntimeException("DB Error"));

        try {
            roleService.CreateRole(requestDTO);
            fail("Expected RuntimeException to be thrown");

        } catch (RuntimeException e) {
            assertEquals("DB Error", e.getMessage());
        }
    }

    // ModelMapper bothtime (request → entity, entity → response) Did the call happen or not?
    @Test
    void createRole_ShouldInvokeModelMapperTwice() {
        RoleRequestDTO requestDTO = new RoleRequestDTO();
        Role role = new Role();
        Role savedRole = new Role();
        RoleResponseDTO responseDTO = new RoleResponseDTO();

        when(modelMapper.map(requestDTO, Role.class)).thenReturn(role);
        when(roleRepository.save(role)).thenReturn(savedRole);
        when(modelMapper.map(savedRole, RoleResponseDTO.class)).thenReturn(responseDTO);

        roleService.CreateRole(requestDTO);

        verify(modelMapper, times(1)).map(requestDTO, Role.class);
        verify(modelMapper, times(1)).map(savedRole, RoleResponseDTO.class);
    }

    //============================ GET ALL ROLE TEST ===================================

    //IF IN DB ROLES ARE EXISTS THEN RETURN CORRECTLY MAPPED
    @Test
    void getAll_ShouldReturnMappedDTOList_WhenRolesExist() {
        // Arrange
        Role role1 = new Role();
        role1.setId(1L);
        role1.setName("ADMIN");

        Role role2 = new Role();
        role2.setId(2L);
        role2.setName("USER");

        when(roleRepository.findAll()).thenReturn(List.of(role1, role2));

        // Act
        List<RoleResponseDTO> result = roleService.getAll();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());

        assertEquals(1L, result.get(0).getId());
        assertEquals("ADMIN", result.get(0).getName());

        assertEquals(2L, result.get(1).getId());
        assertEquals("USER", result.get(1).getName());
    }

    //IF ARE NOT EXISTS THEN RETURN EMPTY LIST
    @Test
    void getAll_ShouldReturnEmptyList_WhenNoRolesExist() {
        // Arrange
        when(roleRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<RoleResponseDTO> result = roleService.getAll();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    //FINDALL() EXACTLY ONLY ONE TIME CALL happen or not
    @Test
    void getAll_ShouldCallFindAllOnce() {
        // Arrange
        when(roleRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        roleService.getAll();

        // Assert
        verify(roleRepository, times(1)).findAll();
    }

    // ID AND NAME CORRECTLY IN DTO SET OR NOT
    @Test
    void getAll_ShouldCorrectlyMapIdAndName() {
        // Arrange
        Role role = new Role();
        role.setId(10L);
        role.setName("MANAGER");

        when(roleRepository.findAll()).thenReturn(List.of(role));

        // Act
        List<RoleResponseDTO> result = roleService.getAll();

        // Assert
        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getId());
        assertEquals("MANAGER", result.get(0).getName());
    }

    //============================= GET BY ID TEST =================================

    //Give Valid ID , Get a Role , DTO is returned.
    @Test
    void getById_ShouldReturnRoleResponseDTO_WhenRoleExists() {
        // Arrange
        Long roleId = 1L;

        Role role = new Role();
        role.setId(roleId);
        role.setName("ADMIN");

        when(roleRepository.findById(roleId)).thenReturn(Optional.of(role));

        // Act
        RoleResponseDTO result = roleService.getById(roleId);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("ADMIN", result.getName());
    }

    //Give Invalid ID, Role Not Found, Exception Thrown.
    @Test
    void getById_ShouldThrowResourceNotFoundException_WhenRoleNotFound() {
        Long roleId = 99L;

        when(roleRepository.findById(roleId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> roleService.getById(roleId)
        );

        assertEquals("Role not found with id: 99", exception.getMessage());
    }

    //Whether findById() was called with the correct ID or not.
    @Test
    void getById_ShouldCallFindByIdWithCorrectId() {
        // Arrange
        Long roleId = 5L;

        Role role = new Role();
        role.setId(roleId);
        role.setName("USER");

        when(roleRepository.findById(roleId)).thenReturn(Optional.of(role));

        // Act
        roleService.getById(roleId);

        // Assert
        verify(roleRepository, times(1)).findById(5L);
    }

    //the id and name of the Role entity were correctly copied into the DTO or not.
    @Test
    void getById_ShouldCorrectlyMapRoleFieldsToDTO() {
        // Arrange
        Long roleId = 3L;

        Role role = new Role();
        role.setId(roleId);
        role.setName("MANAGER");

        when(roleRepository.findById(roleId)).thenReturn(Optional.of(role));

        // Act
        RoleResponseDTO result = roleService.getById(roleId);

        // Assert
        assertEquals(3L, result.getId());
        assertEquals("MANAGER", result.getName());
    }

    //An exception should occur when a null ID is passed.
    @Test
    void getById_ShouldThrowException_WhenIdIsNull() {
        when(roleRepository.findById(null))
                .thenThrow(new IllegalArgumentException("ID must not be null"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> roleService.getById(null)
        );

        assertEquals("ID must not be null", exception.getMessage());
    }

    //An exception should be propagated when a DB error occurs.
    @Test
    void getById_ShouldThrowException_WhenRepositoryFails() {
        // Arrange
        Long roleId = 1L;

        when(roleRepository.findById(roleId))
                .thenThrow(new RuntimeException("DB connection failed"));

        assertThrows(RuntimeException.class, () -> {
            roleService.getById(roleId);
        });
    }

    //=========================== UPDATE ROLE TEST =================================

     //Given Valid ID and DTO, Role is Updated and DTO is Returned.
     @Test
     void updateRole_ShouldReturnUpdatedRoleResponseDTO_WhenValidIdAndDTOProvided() {
         // Arrange
         Long roleId = 1L;

         Role existingRole = new Role();
         existingRole.setId(roleId);
         existingRole.setName("USER");

         RoleRequestDTO requestDTO = new RoleRequestDTO();
         requestDTO.setName("ADMIN");

         Role updatedRole = new Role();
         updatedRole.setId(roleId);
         updatedRole.setName("ADMIN");

         RoleResponseDTO expectedResponse = new RoleResponseDTO();
         expectedResponse.setId(roleId);
         expectedResponse.setName("ADMIN");

         when(roleRepository.findById(roleId)).thenReturn(Optional.of(existingRole));
         when(roleRepository.save(existingRole)).thenReturn(updatedRole);
         when(modelMapper.map(updatedRole, RoleResponseDTO.class)).thenReturn(expectedResponse);

         // Act
         RoleResponseDTO result = roleService.UpdateRole(roleId, requestDTO);

         // Assert
         assertNotNull(result);
         assertEquals(roleId, result.getId());
         assertEquals("ADMIN", result.getName());
     }

     //Given Invalid ID, Exception Thrown.
     @Test
     void updateRole_ShouldThrowResourceNotFoundException_WhenRoleNotFound() {
         Long roleId = 99L;

         RoleRequestDTO requestDTO = new RoleRequestDTO();
         requestDTO.setName("ADMIN");

         when(roleRepository.findById(roleId)).thenReturn(Optional.empty());

         ResourceNotFoundException exception = assertThrows(
                 ResourceNotFoundException.class,
                 () -> roleService.UpdateRole(roleId, requestDTO)
         );

         assertEquals("Role Not Found With Id: 99", exception.getMessage());
     }

    @Test
    void updateRole_ShouldSetNewNameOnRole() {
        // Arrange
        Long roleId = 1L;

        RoleRequestDTO requestDTO = new RoleRequestDTO();
        requestDTO.setName("MANAGER");

        Role existingRole = new Role();
        existingRole.setId(roleId);
        existingRole.setName("USER"); // જૂનું name

        when(roleRepository.findById(roleId)).thenReturn(Optional.of(existingRole));
        when(roleRepository.save(existingRole)).thenReturn(existingRole);
        when(modelMapper.map(existingRole, RoleResponseDTO.class))
                .thenReturn(new RoleResponseDTO());

        // Act
        roleService.UpdateRole(roleId, requestDTO);

        assertEquals("MANAGER", existingRole.getName());
    }

        //Given Valid ID and DTO, Repository Save is Called Once.
        @Test
        void updateRole_ShouldCallRepositorySaveOnce_WhenValidIdAndDTOProvided() {
        // Arrange
            Long roleId = 1L;

            Role existingRole = new Role();
            existingRole.setId(roleId);
            existingRole.setName("USER");

            RoleRequestDTO requestDTO = new RoleRequestDTO();
            requestDTO.setName("ADMIN");

            when(roleRepository.findById(roleId)).thenReturn(Optional.of(existingRole));
            when(roleRepository.save(existingRole)).thenReturn(existingRole);
            when(modelMapper.map(existingRole, RoleResponseDTO.class)).thenReturn(new RoleResponseDTO());

            // Act
            roleService.UpdateRole(roleId, requestDTO);

            // Assert
            verify(roleRepository, times(1)).save(existingRole);
        }

        //An exception should occur when a null ID is passed.
        @Test
        void updateRole_ShouldThrowException_WhenIdIsNull() {
            RoleRequestDTO requestDTO = new RoleRequestDTO();
            requestDTO.setName("ADMIN");

            when(roleRepository.findById(null))
                    .thenThrow(new IllegalArgumentException("ID must not be null"));

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> roleService.UpdateRole(null, requestDTO)
            );

            assertEquals("ID must not be null", exception.getMessage());
        }

        //An exception should be propagated when a DB error occurs during findById.
        @Test
        void updateRole_ShouldThrowException_WhenFindByIdFails() {
            Long roleId = 1L;
            RoleRequestDTO requestDTO = new RoleRequestDTO();
            requestDTO.setName("ADMIN");

            when(roleRepository.findById(roleId))
                    .thenThrow(new RuntimeException("DB connection failed"));

            assertThrows(RuntimeException.class, () -> {
                roleService.UpdateRole(roleId, requestDTO);
            });
        }

         //An exception should be propagated when a DB error occurs during save.
         @Test
         void updateRole_ShouldThrowException_WhenSaveFails() {
             Long roleId = 1L;

             Role existingRole = new Role();
             existingRole.setId(roleId);
             existingRole.setName("USER");

             RoleRequestDTO requestDTO = new RoleRequestDTO();
             requestDTO.setName("ADMIN");

             when(roleRepository.findById(roleId)).thenReturn(Optional.of(existingRole));
             when(roleRepository.save(existingRole))
                     .thenThrow(new RuntimeException("DB connection failed"));

             assertThrows(RuntimeException.class, () -> {
                 roleService.UpdateRole(roleId, requestDTO);
             });
         }

    //=========================== DELETE ROLE TEST ========================

    @Test
    void delete_ShouldDeleteRole_WhenRoleExists(){
        Long roleId = 1L;

        Role role = new Role();
        role.setId(roleId);
        role.setName("USER");

        when(roleRepository.findById(roleId)).thenReturn(Optional.of(role));

        roleService.delete(roleId);

        verify(roleRepository, times(1)).delete(role);
    }


    //Give Invalid ID , Exception Throw
    @Test
    void delete_ShouldThrowException_WhenRoleNotFound() {
        // Arrange
        Long roleId = 99L;

        when(roleRepository.findById(roleId)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> roleService.delete(roleId)
        );

        assertEquals("Role Not Found With Id: 99", exception.getMessage());
    }

    @Test
    void delete_ShouldNeverCallDelete_WhenRoleNotFound() {
        // Arrange
        Long roleId = 99L;

        when(roleRepository.findById(roleId)).thenReturn(Optional.empty());

        // Act
        assertThrows(ResourceNotFoundException.class,
                () -> roleService.delete(roleId)
        );

        // Assert
        verify(roleRepository, never()).delete(any(Role.class));
    }

    @Test
    void delete_ShouldCallFindByIdWithCorrectId() {
        // Arrange
        Long roleId = 5L;

        Role role = new Role();
        role.setId(roleId);

        when(roleRepository.findById(roleId)).thenReturn(Optional.of(role));

        // Act
        roleService.delete(roleId);

        // Assert
        verify(roleRepository, times(1)).findById(5L);
    }

    @Test
    void delete_ShouldDeleteCorrectRoleObject() {
        // Arrange
        Long roleId = 1L;

        Role role = new Role();
        role.setId(roleId);
        role.setName("MANAGER");

        when(roleRepository.findById(roleId)).thenReturn(Optional.of(role));

        // Act
        roleService.delete(roleId);

        // Assert
        verify(roleRepository).delete(role);
    }

    @Test
    void delete_ShouldThrowException_WhenDeleteFails() {
        // Arrange
        Long roleId = 1L;

        Role role = new Role();
        role.setId(roleId);

        when(roleRepository.findById(roleId)).thenReturn(Optional.of(role));
        doThrow(new RuntimeException("DB connection failed"))
                .when(roleRepository).delete(role);

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            roleService.delete(roleId);
        });
    }


}
