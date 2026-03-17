package com.Employees.Employees.User;

import com.Employees.Employees.Designation.Entity.Designation;
import com.Employees.Employees.Designation.Repository.DesignationRepository;
import com.Employees.Employees.Role.Entity.Role;
import com.Employees.Employees.Role.Repository.RoleRepository;
import com.Employees.Employees.User.DTO.UserCreateDTO;
import com.Employees.Employees.User.DTO.UserResponseDTO;
import com.Employees.Employees.User.DTO.UserUpdateDTO;
import com.Employees.Employees.User.Entity.User;
import com.Employees.Employees.User.Repository.UserRepository;
import com.Employees.Employees.User.Service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private DesignationRepository designationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private UserService userService;

    private UserCreateDTO userCreateDTO;
    private Role role;
    private Designation designation;
    private User user;
    private User savedUser;
    private UserResponseDTO responseDTO;


    private User user1;
    private User user2;


    @BeforeEach
    void setUp() {
        // Setup DTO
        userCreateDTO = new UserCreateDTO();
        userCreateDTO.setRoleId(1L);
        userCreateDTO.setDesignationId(2L);
        userCreateDTO.setName("John Doe");
        userCreateDTO.setEmail("john@example.com");

        // Setup Role
        role = new Role();
        role.setId(1L);
        role.setName("ADMIN");

        // Setup Designation
        designation = new Designation();
        designation.setId(2L);
        designation.setName("Senior Engineer");

        // Setup User entity (before save)
        user = new User();
        user.setName("John Doe");

        // Setup saved User (after save, with ID)
        savedUser = new User();
        savedUser.setId(100L);
        savedUser.setName("John Doe");
        savedUser.setRole(role);
        savedUser.setDesignation(designation);

        // Setup response DTO
        responseDTO = new UserResponseDTO();
        responseDTO.setId(100L);
        responseDTO.setName("John Doe");
        responseDTO.setRoleId(1L);
        responseDTO.setDesignation("Senior Engineer");
    }

    @Test
    void createUser_Success_ReturnsUserResponseDTO() {

        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(designationRepository.findById(2L)).thenReturn(Optional.of(designation));
        when(modelMapper.map(any(), eq(User.class))).thenReturn(user);
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(modelMapper.map(any(), eq(UserResponseDTO.class))).thenReturn(responseDTO);

        UserResponseDTO result = userService.createUser(userCreateDTO);

        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals("John Doe", result.getName());
        assertEquals(1L, result.getRoleId());
        assertEquals("Senior Engineer", result.getDesignation());

        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void createUser_Success_SetsRoleAndDesignationOnUser() {

        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(designationRepository.findById(2L)).thenReturn(Optional.of(designation));
        when(modelMapper.map(userCreateDTO, User.class)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(savedUser);
        when(modelMapper.map(savedUser, UserResponseDTO.class)).thenReturn(responseDTO);

        userService.createUser(userCreateDTO);

        assertEquals(role, user.getRole());
        assertEquals(designation, user.getDesignation());
    }

    @Test
    void createUser_Success_DesignationIdSetInResponse() {

        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(designationRepository.findById(2L)).thenReturn(Optional.of(designation));
        when(modelMapper.map(any(), eq(User.class))).thenReturn(user);
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(modelMapper.map(any(), eq(UserResponseDTO.class))).thenReturn(responseDTO);

        UserResponseDTO result = userService.createUser(userCreateDTO);

        assertEquals(designation.getName(), result.getDesignation());
    }

    @Test
    void createUser_WhenSavedUserHasNullDesignation_DesignationNotSetInResponse() {

        savedUser.setDesignation(null);

        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(designationRepository.findById(2L)).thenReturn(Optional.of(designation));
        responseDTO.setDesignation(null);
        when(modelMapper.map(any(), eq(User.class))).thenReturn(user);
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(modelMapper.map(any(), eq(UserResponseDTO.class))).thenReturn(responseDTO);

        UserResponseDTO result = userService.createUser(userCreateDTO);

        assertNull(result.getDesignation());
    }

    @Test
    void createUser_WhenRoleIdIsNull_ThrowsRuntimeException() {

        userCreateDTO.setRoleId(null);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.createUser(userCreateDTO));

        assertEquals("Role ID cannot be null", ex.getMessage());

        verifyNoInteractions(roleRepository, designationRepository, userRepository);
    }


    @Test
    void createUser_WhenDesignationIdIsNull_ThrowsRuntimeException() {

        userCreateDTO.setDesignationId(null);


        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.createUser(userCreateDTO));

        assertEquals("Designation ID cannot be null", ex.getMessage());

        verifyNoInteractions(designationRepository, userRepository);
        verify(roleRepository, never()).findById(any());
    }

    @Test
    void createUser_WhenRoleNotFound_ThrowsRuntimeException() {

        when(roleRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.createUser(userCreateDTO));

        assertEquals("Role not found with id: 1", ex.getMessage());

        verifyNoInteractions(userRepository);
    }

    @Test
    void createUser_WhenDesignationNotFound_ThrowsRuntimeException() {

        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(designationRepository.findById(2L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.createUser(userCreateDTO));

        assertEquals("Designation Not Found with id: 2", ex.getMessage());

        verifyNoInteractions(userRepository);
    }

    @Test
    void createUser_Success_VerifiesAllRepositoryInteractions() {

        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(designationRepository.findById(2L)).thenReturn(Optional.of(designation));
        when(modelMapper.map(userCreateDTO, User.class)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(savedUser);
        when(modelMapper.map(savedUser, UserResponseDTO.class)).thenReturn(responseDTO);

        userService.createUser(userCreateDTO);

        verify(roleRepository, times(1)).findById(1L);
        verify(designationRepository, times(1)).findById(2L);
        verify(userRepository, times(1)).save(user);
        verify(modelMapper, times(1)).map(userCreateDTO, User.class);
        verify(modelMapper, times(1)).map(savedUser, UserResponseDTO.class);
        verifyNoMoreInteractions(roleRepository, designationRepository, userRepository);
    }

    @Test
    void createUser_WhenRoleIdNull_NoRepositoriesCalledAtAll() {
        // Arrange
        userCreateDTO.setRoleId(null);

        // Act & Assert
        assertThrows(RuntimeException.class, () -> userService.createUser(userCreateDTO));

        verifyNoInteractions(roleRepository, designationRepository, userRepository, modelMapper);
    }

    //========================== GET ALL USER TESTS ==============================


    @BeforeEach

    void setUps() {
        user1 = new User();
        user1.setId(1L);
        user1.setName("Alice");

        user2 = new User();
        user2.setId(2L);
        user2.setName("Bob");
    }

    @Test
    void getAllUser_WhenUsersExist_ReturnsAllUsers() {
        // Arrange
        when(userRepository.findAll()).thenReturn(Arrays.asList(user1, user2));

        // Act
        List<User> result = userService.getAllUser();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Alice", result.get(0).getName());
        assertEquals("Bob", result.get(1).getName());

        verify(userRepository, times(1)).findAll();
    }

    @Test
    void getAllUser_WhenNoUsersExist_ReturnsEmptyList() {
        // Arrange
        when(userRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<User> result = userService.getAllUser();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(userRepository, times(1)).findAll();
    }

    @Test
    void getAllUser_WhenSingleUserExists_ReturnsSingleElementList() {
        // Arrange
        when(userRepository.findAll()).thenReturn(Collections.singletonList(user1));

        // Act
        List<User> result = userService.getAllUser();

        // Assert
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());

        verify(userRepository, times(1)).findAll();
    }

    @Test
    void getAllUser_ReturnsExactRepositoryResult() {

        List<User> expected = Arrays.asList(user1, user2);
        when(userRepository.findAll()).thenReturn(expected);

        List<User> result = userService.getAllUser();

        assertSame(expected, result);
    }

    @Test
    void getUserById_WhenUserExists_ReturnsUser() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(user1));

        // Act
        User result = userService.getUserById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Alice", result.getName());

        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    void getUserById_WhenUserNotFound_ThrowsRuntimeException() {
        // Arrange
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.getUserById(99L));

        assertEquals("User Not found with id : 99", ex.getMessage());

        verify(userRepository, times(1)).findById(99L);
    }

    @Test
    void getUserById_WhenUserNotFound_ExceptionMessageContainsId() {
        // Arrange
        Long missingId = 42L;
        when(userRepository.findById(missingId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.getUserById(missingId));

        assertTrue(ex.getMessage().contains(String.valueOf(missingId)));
    }

    @Test
    void getUserById_CallsRepositoryWithCorrectId() {
        // Arrange
        when(userRepository.findById(2L)).thenReturn(Optional.of(user2));

        // Act
        userService.getUserById(2L);

        // Assert
        verify(userRepository, times(1)).findById(2L);
        verify(userRepository, never()).findById(1L);
    }

    @Test
    void getUserById_WhenUserExists_ReturnsExactUserObject() {

        when(userRepository.findById(1L)).thenReturn(Optional.of(user1));

        User result = userService.getUserById(1L);

        assertSame(user1, result);
    }

    @Test
    void getUserById_NoOtherRepositoryMethodsCalled() {

        when(userRepository.findById(1L)).thenReturn(Optional.of(user1));

        userService.getUserById(1L);

        verify(userRepository, times(1)).findById(1L);
        verifyNoMoreInteractions(userRepository);
    }

    //========================== UPDATE EMPLOYEE TEST ===========================
    @InjectMocks

    private User existingUser;
    private Role existingRole;
    private Role newRole;
    private UserUpdateDTO updateDTO;
    private User updatedUser;

    @BeforeEach
        void setUpss() {
            // Existing role
            existingRole = new Role();
            existingRole.setId(1L);
            existingRole.setName("USER");

            // New role (for role-change tests)
            newRole = new Role();
            newRole.setId(2L);
            newRole.setName("ADMIN");

            // Existing user in DB
            existingUser = new User();
            existingUser.setId(10L);
            existingUser.setName("Alice");
            existingUser.setSalary(50000.0);
            existingUser.setDepartment("Engineering");
            existingUser.setRole(existingRole);

            updateDTO = new UserUpdateDTO();
            updateDTO.setName("Alice Updated");
            updateDTO.setSalary(60000.0);
            updateDTO.setDepartment("HR");
            updateDTO.setRoleId(2L);

            // Simulated saved user after update
            updatedUser = new User();
            updatedUser.setId(10L);
            updatedUser.setName("Alice Updated");
            updatedUser.setSalary(60000.0);
            updatedUser.setDepartment("HR");
            updatedUser.setRole(newRole);

            // Response DTO
            responseDTO = new UserResponseDTO();
            responseDTO.setId(10L);
            responseDTO.setName("Alice Updated");
        }


        @Test
        void updateUser_AllFieldsProvided_ReturnsUpdatedResponse() {

            when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
            when(roleRepository.findById(2L)).thenReturn(Optional.of(newRole));
            when(userRepository.save(existingUser)).thenReturn(updatedUser);
            when(modelMapper.map(updatedUser, UserResponseDTO.class)).thenReturn(responseDTO);

            UserResponseDTO result = userService.Updateuser(10L, updateDTO);

            assertNotNull(result);
            assertEquals(10L, result.getId());
            assertEquals("Alice Updated", result.getName());
            assertEquals(2L, result.getRoleId());

            verify(userRepository, times(1)).save(existingUser);
        }

        @Test
        void updateUser_AllFieldsProvided_UpdatesUserEntityBeforeSave() {

            when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
            when(roleRepository.findById(2L)).thenReturn(Optional.of(newRole));
            when(userRepository.save(existingUser)).thenReturn(updatedUser);
            when(modelMapper.map(updatedUser, UserResponseDTO.class)).thenReturn(responseDTO);


            userService.Updateuser(10L, updateDTO);


            assertEquals("Alice Updated", existingUser.getName());
            assertEquals(60000.0, existingUser.getSalary());
            assertEquals("HR", existingUser.getDepartment());
            assertEquals(newRole, existingUser.getRole());
        }

        @Test
        void updateUser_NullName_NameNotOverwritten() {

            updateDTO.setName(null);
            when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
            when(roleRepository.findById(2L)).thenReturn(Optional.of(newRole));
            when(userRepository.save(existingUser)).thenReturn(updatedUser);
            when(modelMapper.map(updatedUser, UserResponseDTO.class)).thenReturn(responseDTO);

            userService.Updateuser(10L, updateDTO);

            assertEquals("Alice", existingUser.getName());
        }

        @Test
        void updateUser_NullSalary_SalaryNotOverwritten() {

            updateDTO.setSalary(null);
            when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
            when(roleRepository.findById(2L)).thenReturn(Optional.of(newRole));
            when(userRepository.save(existingUser)).thenReturn(updatedUser);
            when(modelMapper.map(updatedUser, UserResponseDTO.class)).thenReturn(responseDTO);

            userService.Updateuser(10L, updateDTO);

            assertEquals(50000.0, existingUser.getSalary());
        }

        @Test
        void updateUser_NullDepartment_DepartmentNotOverwritten() {

            updateDTO.setDepartment(null);
            when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
            when(roleRepository.findById(2L)).thenReturn(Optional.of(newRole));
            when(userRepository.save(existingUser)).thenReturn(updatedUser);
            when(modelMapper.map(updatedUser, UserResponseDTO.class)).thenReturn(responseDTO);

            userService.Updateuser(10L, updateDTO);

            assertEquals("Engineering", existingUser.getDepartment());
        }

        @Test
        void updateUser_NullRoleId_RoleNotChangedAndRoleRepoNotCalled() {

            updateDTO.setRoleId(null);
            when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
            when(userRepository.save(existingUser)).thenReturn(updatedUser);
            when(modelMapper.map(updatedUser, UserResponseDTO.class)).thenReturn(responseDTO);

            userService.Updateuser(10L, updateDTO);

            assertEquals(existingRole, existingUser.getRole());
            verifyNoInteractions(roleRepository);
        }

        @Test
        void updateUser_AllNullFields_NoFieldsChanged_SaveStillCalled() {
            // Arrange
            UserUpdateDTO emptyDTO = new UserUpdateDTO(); // all nulls
            when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
            when(userRepository.save(existingUser)).thenReturn(updatedUser);
            when(modelMapper.map(updatedUser, UserResponseDTO.class)).thenReturn(responseDTO);

            userService.Updateuser(10L, emptyDTO);

            assertEquals("Alice", existingUser.getName());
            assertEquals(50000.0, existingUser.getSalary());
            assertEquals("Engineering", existingUser.getDepartment());
            assertEquals(existingRole, existingUser.getRole());
            verify(userRepository, times(1)).save(existingUser);
            verifyNoInteractions(roleRepository);
        }

        @Test
        void updateUser_WhenUserNotFound_ThrowsRuntimeException() {

            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> userService.Updateuser(99L, updateDTO));

            assertEquals("User Not Found with id: 99", ex.getMessage());
        }

        @Test
        void updateUser_WhenUserNotFound_NoSaveOrRoleCall() {

            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () -> userService.Updateuser(99L, updateDTO));

            verify(userRepository, never()).save(any());
            verifyNoInteractions(roleRepository);
        }

        @Test
        void updateUser_WhenUserNotFound_ExceptionMessageContainsId() {

            Long missingId = 55L;
            when(userRepository.findById(missingId)).thenReturn(Optional.empty());

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> userService.Updateuser(missingId, updateDTO));

            assertTrue(ex.getMessage().contains(String.valueOf(missingId)));
        }

        @Test
        void updateUser_WhenRoleNotFound_ThrowsRuntimeException() {

            when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
            when(roleRepository.findById(2L)).thenReturn(Optional.empty());

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> userService.Updateuser(10L, updateDTO));

            assertEquals("Role Not Found With id: 2", ex.getMessage());
        }

        @Test
        void updateUser_WhenRoleNotFound_SaveNeverCalled() {

            when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
            when(roleRepository.findById(2L)).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () -> userService.Updateuser(10L, updateDTO));

            verify(userRepository, never()).save(any());
        }

        @Test
        void updateUser_WhenRoleNotFound_ExceptionMessageContainsRoleId() {
            when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
            when(roleRepository.findById(2L)).thenReturn(Optional.empty());

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> userService.Updateuser(10L, updateDTO));

            assertTrue(ex.getMessage().contains(String.valueOf(updateDTO.getRoleId())));
        }


        @Test
        void updateUser_WhenUpdatedUserHasRole_ResponseRoleIdIsSet() {

            updatedUser.setRole(newRole);
            when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
            when(roleRepository.findById(2L)).thenReturn(Optional.of(newRole));
            when(userRepository.save(existingUser)).thenReturn(updatedUser);
            when(modelMapper.map(updatedUser, UserResponseDTO.class)).thenReturn(responseDTO);

            UserResponseDTO result = userService.Updateuser(10L, updateDTO);

            assertEquals(2L, result.getRoleId());
        }

        @Test
        void updateUser_WhenUpdatedUserHasNullRole_ResponseRoleIdIsNull() {

            updatedUser.setRole(null);
            updateDTO.setRoleId(null);
            when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
            when(userRepository.save(existingUser)).thenReturn(updatedUser);
            when(modelMapper.map(updatedUser, UserResponseDTO.class)).thenReturn(responseDTO);

            UserResponseDTO result = userService.Updateuser(10L, updateDTO);


            assertNull(result.getRoleId());
        }

        @Test
        void updateUser_VerifiesAllInteractionsInOrder() {

            when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
            when(roleRepository.findById(2L)).thenReturn(Optional.of(newRole));
            when(userRepository.save(existingUser)).thenReturn(updatedUser);
            when(modelMapper.map(updatedUser, UserResponseDTO.class)).thenReturn(responseDTO);

            userService.Updateuser(10L, updateDTO);

            verify(userRepository, times(1)).findById(10L);
            verify(roleRepository, times(1)).findById(2L);
            verify(userRepository, times(1)).save(existingUser);
            verify(modelMapper, times(1)).map(updatedUser, UserResponseDTO.class);
            verifyNoMoreInteractions(userRepository, roleRepository, modelMapper);
        }

//============================ DELETE TEST =====================================
    @Test
    void deleteUser_Success_WhenUserExists() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.deleteUser(1L);

        verify(userRepository, times(1)).delete(user);
    }

    @Test
    void deleteUser_ThrowsException_WhenUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> userService.deleteUser(99L));

        assertEquals("User Not Found with id: 99", exception.getMessage());
        verify(userRepository, never()).delete(any());
    }
}
