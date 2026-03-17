package com.Employees.Employees.User;

import com.Employees.Employees.User.Controller.UserController;
import com.Employees.Employees.User.DTO.UserCreateDTO;
import com.Employees.Employees.User.DTO.UserResponseDTO;
import com.Employees.Employees.User.DTO.UserUpdateDTO;
import com.Employees.Employees.User.Entity.User;
import com.Employees.Employees.User.Service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    private User user;
    private UserUpdateDTO userUpdateDTO;
    private UserResponseDTO userResponseDTO;
    private List<User> userList;

    @BeforeEach
    void setUp() {
        // User list
        User user1 = new User();
        user1.setId(1L);
        user1.setName("Mayank");

        User user2 = new User();
        user2.setId(2L);
        user2.setName("Balkrushna");

        userList = Arrays.asList(user1, user2);

        // Single user
        user = new User();
        user.setId(1L);
        user.setName("Mayank");

        // Update DTOs
        userUpdateDTO = new UserUpdateDTO();
        userUpdateDTO.setName("Updated Name");

        userResponseDTO = new UserResponseDTO();
        userResponseDTO.setId(1L);
        userResponseDTO.setName("Updated Name");
    }

    // ===================== GET ALL TEST =====================

    @Test
    void testGetAllUser() throws Exception {
        when(userService.getAllUser()).thenReturn(userList);

        mockMvc.perform(get("/users/getAll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Mayank"));

        verify(userService, times(1)).getAllUser();
    }

    // ===================== GET BY ID TEST =====================

    @Test
    void testGetUserById_Success() throws Exception {
        when(userService.getUserById(1L)).thenReturn(user);

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mayank"));

        verify(userService).getUserById(1L);
    }

    @Test
    void testGetUserById_UserNotFound() throws Exception {
        when(userService.getUserById(1L))
                .thenThrow(new RuntimeException("User not found"));

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isInternalServerError());

        verify(userService).getUserById(1L);
    }

    // ===================== CREATE TEST =====================

    @Test
    void testCreateUser_Success() throws Exception {
        UserCreateDTO dto = new UserCreateDTO();
        dto.setName("Mayank");
        dto.setEmail("mayank@gmail.com");
        dto.setSalary(50000.0);
        dto.setRoleId(1L);
        dto.setDesignationId(2L);
        dto.setDepartment("It");

        UserResponseDTO responseDTO = new UserResponseDTO();
        responseDTO.setId(1L);
        responseDTO.setName("Mayank");
        responseDTO.setEmail("mayank@gmail.com");

        when(userService.createUser(any(UserCreateDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(post("/users/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mayank"))
                .andExpect(jsonPath("$.email").value("mayank@gmail.com"));
    }

    @Test
    void testCreateUser_Exception() throws Exception {
        UserCreateDTO dto = new UserCreateDTO();
        dto.setName("Mayank");
        dto.setEmail("mayank@gmail.com");
        dto.setSalary(50000.0);
        dto.setRoleId(1L);
        dto.setDesignationId(2L);
        dto.setDepartment("It");

        when(userService.createUser(any(UserCreateDTO.class)))
                .thenThrow(new RuntimeException("User creation failed"));

        mockMvc.perform(post("/users/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testCreateUser_ValidationFail() throws Exception {
        UserCreateDTO dto = new UserCreateDTO();
        dto.setName("");
        dto.setEmail("invalid-email");

        mockMvc.perform(post("/users/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    // ===================== UPDATE TEST =====================

    @Test
    void testUpdateUser_Success() throws Exception {
        when(userService.Updateuser(eq(1L), any(UserUpdateDTO.class)))
                .thenReturn(userResponseDTO);

        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userUpdateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"));

        verify(userService, times(1)).Updateuser(eq(1L), any(UserUpdateDTO.class));
    }

    @Test
    void testUpdateUser_Exception() throws Exception {
        when(userService.Updateuser(eq(1L), any(UserUpdateDTO.class)))
                .thenThrow(new RuntimeException("User not found"));

        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userUpdateDTO)))
                .andExpect(status().isInternalServerError());

        verify(userService, times(1)).Updateuser(eq(1L), any(UserUpdateDTO.class));
    }

    // ===================== DELETE TEST =====================

    @Test
    void testDeleteUser_Success() throws Exception {
        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Employee Deleted SuccessFully"));

        verify(userService, times(1)).deleteUser(1L);
    }

    @Test
    void testDeleteUser_Exception() throws Exception {
        doThrow(new RuntimeException("User not found"))
                .when(userService).deleteUser(1L);

        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isInternalServerError());

        verify(userService, times(1)).deleteUser(1L);
    }
}