package com.Employees.Employees.Designation;

import com.Employees.Employees.Designation.Controller.DesignationController;
import com.Employees.Employees.Designation.DTO.DesignationRequestDTO;
import com.Employees.Employees.Designation.DTO.DesignationResponseDTO;
import com.Employees.Employees.Designation.Service.DesignationService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DesignationController.class)
public class DesignationControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DesignationService designationService;

    @Autowired
    private ObjectMapper objectMapper;

    // ================= CREATE =================

    @Test
    void createDesignation_success() throws Exception {
        DesignationRequestDTO request = new DesignationRequestDTO();
        request.setName("Mayank");

        DesignationResponseDTO response = new DesignationResponseDTO(1L, "Mayank");

        Mockito.when(designationService.CreateDesignation(any()))
                .thenReturn(response);

        mockMvc.perform(post("/designation/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Mayank"));

        Mockito.verify(designationService).CreateDesignation(any());
    }

    @Test
    void createDesignation_nullBody() throws Exception {
        mockMvc.perform(post("/designation/create")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createDesignation_invalidJson() throws Exception {
        mockMvc.perform(post("/designation/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ invalid json }"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createDesignation_validationFail_blankName() throws Exception {
        DesignationRequestDTO request = new DesignationRequestDTO();
        request.setName("");

        mockMvc.perform(post("/designation/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createDesignation_serviceThrowsException() throws Exception {
        DesignationRequestDTO request = new DesignationRequestDTO();
        request.setName("Mayank");

        Mockito.when(designationService.CreateDesignation(any()))
                .thenThrow(new RuntimeException("Error"));

        mockMvc.perform(post("/designation/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError());
    }

    // ================= GET ALL =================

    @Test
    void getAll_success() throws Exception {
        Mockito.when(designationService.getAll())
                .thenReturn(List.of(
                        new DesignationResponseDTO(1L, "Mayank"),
                        new DesignationResponseDTO(2L, "HR")
                ));

        mockMvc.perform(get("/designation/getAll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getAll_emptyList() throws Exception {
        Mockito.when(designationService.getAll())
                .thenReturn(List.of());

        mockMvc.perform(get("/designation/getAll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getAll_serviceException() throws Exception {
        Mockito.when(designationService.getAll())
                .thenThrow(new RuntimeException());

        mockMvc.perform(get("/designation/getAll"))
                .andExpect(status().isInternalServerError());
    }

    // ================= GET BY ID =================

    @Test
    void getById_success() throws Exception {
        Mockito.when(designationService.getById(1L))
                .thenReturn(new DesignationResponseDTO(1L, "Mayank"));

        mockMvc.perform(get("/designation/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getById_notFound() throws Exception {
        Mockito.when(designationService.getById(1L))
                .thenThrow(new RuntimeException("Not found"));

        mockMvc.perform(get("/designation/1"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void getById_invalidPathVariable() throws Exception {
        mockMvc.perform(get("/designation/mama"))
                .andExpect(status().isBadRequest());
    }

    // ================= UPDATE =================

    @Test
    void update_success() throws Exception {
        DesignationRequestDTO request = new DesignationRequestDTO();
        request.setName("Updated");

        Mockito.when(designationService.updateDesignation(eq(1L), any()))
                .thenReturn(new DesignationResponseDTO(1L, "Updated"));

        mockMvc.perform(put("/designation/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated"));
    }

    @Test
    void update_nullBody() throws Exception {
        mockMvc.perform(put("/designation/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_validationFail() throws Exception {
        DesignationRequestDTO request = new DesignationRequestDTO();
        request.setName("");

        mockMvc.perform(put("/designation/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_notFound() throws Exception {
        DesignationRequestDTO request = new DesignationRequestDTO();
        request.setName("Updated");

        Mockito.when(designationService.updateDesignation(eq(1L), any()))
                .thenThrow(new RuntimeException());

        mockMvc.perform(put("/designation/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void update_invalidId() throws Exception {
        mockMvc.perform(put("/designation/abc")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    // ================= DELETE =================

    @Test
    void delete_success() throws Exception {
        Mockito.doNothing().when(designationService).delete(1L);

        mockMvc.perform(delete("/designation/1"))
                .andExpect(status().isNoContent());

        Mockito.verify(designationService).delete(1L);
    }

    @Test
    void delete_notFound() throws Exception {
        Mockito.doThrow(new RuntimeException())
                .when(designationService).delete(1L);

        mockMvc.perform(delete("/designation/1"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void delete_invalidId() throws Exception {
        mockMvc.perform(delete("/designation/abc"))
                .andExpect(status().isBadRequest());
    }

}
