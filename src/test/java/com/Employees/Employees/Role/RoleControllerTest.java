package com.Employees.Employees.Role;

import com.Employees.Employees.Role.Controller.RoleController;
import com.Employees.Employees.Role.DTO.RoleRequestDTO;
import com.Employees.Employees.Role.DTO.RoleResponseDTO;
import com.Employees.Employees.Role.Service.RoleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RoleController.class)
class RoleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RoleService roleService;

    @Autowired
    private ObjectMapper objectMapper;

    // ================= CREATE =================

    @Test
    void createRole_success() throws Exception {

        RoleRequestDTO req = new RoleRequestDTO();
        req.setName("ADMIN");

        RoleResponseDTO res = new RoleResponseDTO();
        res.setId(1L);
        res.setName("ADMIN");

        when(roleService.CreateRole(any())).thenReturn(res);

        mockMvc.perform(post("/roles/Create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("ADMIN"));
    }

    @Test
    void createRole_nullBody() throws Exception {

        mockMvc.perform(post("/roles/Create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createRole_invalidJson() throws Exception {

        mockMvc.perform(post("/roles/Create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{name:}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createRole_missingContentType() throws Exception {

        mockMvc.perform(post("/roles/Create")
                        .content("{}"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void createRole_nullField_validationFail() throws Exception {

        RoleRequestDTO req = new RoleRequestDTO();
        req.setName(null);

        mockMvc.perform(post("/roles/Create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createRole_serviceThrows() throws Exception {

        when(roleService.CreateRole(any()))
                .thenThrow(new RuntimeException());

        RoleRequestDTO req = new RoleRequestDTO();
        req.setName("ADMIN");

        mockMvc.perform(post("/roles/Create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());
    }

    // ================= GET ALL =================

    @Test
    void getAll_success() throws Exception {

        when(roleService.getAll()).thenReturn(List.of());

        mockMvc.perform(get("/roles/getAll"))
                .andExpect(status().isOk());
    }

    @Test
    void getAll_multipleData() throws Exception {

        RoleResponseDTO r1 = new RoleResponseDTO();
        r1.setId(1L);

        RoleResponseDTO r2 = new RoleResponseDTO();
        r2.setId(2L);

        when(roleService.getAll()).thenReturn(List.of(r1, r2));

        mockMvc.perform(get("/roles/getAll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2));
    }

    @Test
    void getAll_serviceException() throws Exception {

        when(roleService.getAll()).thenThrow(new RuntimeException());

        mockMvc.perform(get("/roles/getAll"))
                .andExpect(status().isNotFound());
    }

    // ================= GET BY ID =================

    @Test
    void getById_success() throws Exception {

        RoleResponseDTO res = new RoleResponseDTO();
        res.setId(1L);

        when(roleService.getById(1L)).thenReturn(res);

        mockMvc.perform(get("/roles/{id}", 1L))
                .andExpect(status().isOk());
    }

    @Test
    void getById_notFound() throws Exception {

        when(roleService.getById(1L))
                .thenThrow(new RuntimeException());

        mockMvc.perform(get("/roles/{id}", 1L))
                .andExpect(status().isNotFound());
    }

    @Test
    void getById_invalidIdType() throws Exception {

        mockMvc.perform(get("/roles/{id}", "abc"))
                .andExpect(status().isBadRequest());
    }

    // ================= UPDATE =================

    @Test
    void update_success() throws Exception {

        RoleRequestDTO req = new RoleRequestDTO();
        req.setName("ADMIN");

        RoleResponseDTO res = new RoleResponseDTO();
        res.setId(1L);

        when(roleService.UpdateRole(eq(1L), any())).thenReturn(res);

        mockMvc.perform(put("/roles/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    @Test
    void update_notFound() throws Exception {

        when(roleService.UpdateRole(eq(1L), any()))
                .thenThrow(new RuntimeException());

        RoleRequestDTO req = new RoleRequestDTO();
        req.setName("ADMIN");

        mockMvc.perform(put("/roles/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());
    }

    @Test
    void update_nullBody() throws Exception {

        mockMvc.perform(put("/roles/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_invalidJson() throws Exception {

        mockMvc.perform(put("/roles/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_missingContentType() throws Exception {

        mockMvc.perform(put("/roles/{id}", 1L)
                        .content("{}"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void update_invalidIdType() throws Exception {

        mockMvc.perform(put("/roles/{id}", "abc")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_nullField_validationFail() throws Exception {

        RoleRequestDTO req = new RoleRequestDTO();
        req.setName(null);

        mockMvc.perform(put("/roles/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    // ================= DELETE =================

    @Test
    void delete_success() throws Exception {

        doNothing().when(roleService).delete(1L);

        mockMvc.perform(delete("/roles/{id}", 1L))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_notFound() throws Exception {

        doThrow(new RuntimeException()).when(roleService).delete(1L);

        mockMvc.perform(delete("/roles/{id}", 1L))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_invalidIdType() throws Exception {

        mockMvc.perform(delete("/roles/{id}", "abc"))
                .andExpect(status().isBadRequest());
    }


}