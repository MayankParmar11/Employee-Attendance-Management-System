package com.Employees.Employees.Department;

// JUnit

import com.Employees.Employees.Department.Controller.DepartmentController;
import com.Employees.Employees.Department.DTO.DepartmentRequestDTO;
import com.Employees.Employees.Department.DTO.DepartmentResponseDTO;
import com.Employees.Employees.Department.Service.DepartmentService;
import com.Employees.Employees.Exception.ResourceNotFoundException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(DepartmentController.class)
public class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DepartmentService departmentService;

    private ObjectMapper objectMapper = new ObjectMapper();

    //============================ CREATE DEPARTMENT TEST ==========================
    @Test
    void createDepartment_success() throws Exception {

        DepartmentRequestDTO request = new DepartmentRequestDTO();
        request.setName("IT");
        request.setDescription("Description");

        DepartmentResponseDTO response = new DepartmentResponseDTO();
        response.setId(1L);
        response.setName("IT");
        response.setDescription("Description");

        when(departmentService.CreateDepartment(any()))
                .thenReturn(response);

        mockMvc.perform(post("/department/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("IT"));
    }

    //VALIDATION FAIL (EMPTY NAME)
    @Test
    void createDepartment_validationFail_emptyName() throws Exception {
        DepartmentRequestDTO request = new DepartmentRequestDTO();
        request.setName(""); // invalid

        mockMvc.perform(post("/department/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    //VALIDATION FAIL (NULL NAME)
    @Test
    void createDepartment_ValidationFail_nullName() throws Exception {

        DepartmentRequestDTO request = new DepartmentRequestDTO();
        request.setName("");

        mockMvc.perform(post("/department/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

    }

    // INVALID JSON
    @Test
    void createDepartment_invalidJson() throws Exception {

        String invalidJson = "{name : IT}";

        mockMvc.perform(post("/department/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                        .andExpect(status().isBadRequest());
    }

    //SERVICE THROW EXCEPTION
    @Test
    void createDepartment_serviceThrowException() throws Exception{

        DepartmentRequestDTO request = new DepartmentRequestDTO();
        request.setName("IT");
        request.setDescription("Description");

        when(departmentService.CreateDepartment(any()))
                .thenThrow(new RuntimeException("DB Error"));

        mockMvc.perform(post("/department/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                        .andExpect(status().isInternalServerError());

    }

    //Missing Body
    @Test
    void createDepartment_missingBody() throws Exception{

        mockMvc.perform(post("/department/create")
                        .contentType(MediaType.APPLICATION_JSON))
                        .andExpect(status().isBadRequest());
    }

    // VERIFY SERVICE CALLED
    @Test
    void createDepartment_verifyServiceCalled() throws Exception {

        DepartmentRequestDTO request = new DepartmentRequestDTO();
        request.setName("IT");
        request.setDescription("Description");

        DepartmentResponseDTO response = new DepartmentResponseDTO();
        response.setId(1L);
        response.setName("IT");
        response.setDescription("Description");

        when(departmentService.CreateDepartment(any()))
                .thenReturn(response);

        mockMvc.perform(post("/department/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        verify(departmentService, times(1))
                .CreateDepartment(any());
    }

    //======================== GET ALL DEPARTMENT TEST ===========================
    @Test
    void getAllDepartment_success() throws Exception {

        List<DepartmentResponseDTO> list = new ArrayList<>();

        DepartmentResponseDTO d1 = new DepartmentResponseDTO();
        d1.setId(1L);
        d1.setName("IT");

        DepartmentResponseDTO d2 = new DepartmentResponseDTO();
        d2.setId(2L);
        d2.setName("HR");

        list.add(d1);
        list.add(d2);

        when(departmentService.getAllDepartment()).thenReturn(list);

        mockMvc.perform(get("/department/getAll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].name").value("IT"))
                .andExpect(jsonPath("$[1].name").value("HR"));
    }

    // Empty List Case
    @Test
    void getAllDepartment_emptyList() throws Exception {

        when(departmentService.getAllDepartment()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/department/getAll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));
    }

    // Service Throw Exception
    @Test
    void getAllDepartment_serviceException() throws Exception {

        when(departmentService.getAllDepartment())
                .thenThrow(new RuntimeException("Database Error"));

        mockMvc.perform(get("/department/getAll"))
                .andExpect(status().isInternalServerError());
    }

    //Verify service called once
    @Test
    void getAllDepartment_verifyService() throws Exception {

        when(departmentService.getAllDepartment()).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/department/getAll"))
                .andExpect(status().isOk());

        verify(departmentService , times(1)).getAllDepartment();
    }

    //Response Content Type Check
    @Test
    void getAllDepartment_contentTypeCheck() throws Exception {

        when(departmentService.getAllDepartment()).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/department/getAll"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    //Null Response (Edge Case)
    @Test
    void getAllDepartment_NullResponse() throws  Exception{
        when(departmentService.getAllDepartment()).thenReturn(null);

        mockMvc.perform(get("/department/getAll"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    //============================== GET BY ID TEST ===============================
    //VALID ID
    @Test
    void getByIdDepartment_success() throws Exception {

        DepartmentResponseDTO response = new DepartmentResponseDTO();
        response.setId(1L);
        response.setName("Java");
        response.setDescription("Java Developer");

        when(departmentService.getDepartmentById(1L)).thenReturn(response);

        mockMvc.perform(get("/department/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Java"))
                .andExpect(jsonPath("$.description").value("Java Developer"));
    }

    //Not Found Case (Exception)
    @Test
    void getDepartmentById_notFound() throws Exception{

        when(departmentService.getDepartmentById(1L))
                .thenThrow(new RuntimeException("Department Not Found"));

        mockMvc.perform(get("/department/1"))
                .andExpect(status().isInternalServerError());
    }

    //Invalid ID (String instead of number)
    @Test
    void getDepartmentById_invalidIdFound() throws Exception{

        mockMvc.perform(get("/department/abd"))
                .andExpect(status().isBadRequest());
    }

    //Negative ID (Edge Case)
    @Test
    void getDepartmentById_negativeId() throws Exception{
        when(departmentService.getDepartmentById(-1L))
                .thenThrow(new RuntimeException("Invalid Id"));

        mockMvc.perform(get("/department/-1"))
                .andExpect(status().isInternalServerError());
    }

    //Zero ID (Edge Case)
    @Test
    void getDepartmentById_zeroId() throws Exception{
        when(departmentService.getDepartmentById(0L))
                .thenThrow(new RuntimeException("Invalid Id"));

        mockMvc.perform(get("/department/0"))
                .andExpect(status().isInternalServerError());
    }

    //Service Call Verification
    @Test
    void getDepartmentById_verifyServiceCall() throws  Exception{

        DepartmentResponseDTO response = new DepartmentResponseDTO();
        response.setId(1L);
        response.setName("Coding");
        response.setDescription("Java Coding");

        when(departmentService.getDepartmentById(1L))
                .thenReturn(response);
        mockMvc.perform(get("/department/1"))
                .andExpect(status().isOk());

        verify(departmentService , times(1)).getDepartmentById(1L);
    }

    //Response Content Type Check
    @Test
    void getDepartmentById_contentType() throws Exception{
        DepartmentResponseDTO response = new DepartmentResponseDTO();
        response.setId(1L);
        response.setName("Coding");
        response.setDescription("Java Coding");

        when(departmentService.getDepartmentById(1L)).thenReturn(response);

        mockMvc.perform(get("/department/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    //Null Response (Rare Edge Case)
    @Test
    void getDepartmentById_nullResponse() throws Exception{

        when(departmentService.getDepartmentById(1L)).thenReturn(null);

        mockMvc.perform(get("/department/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    //Large ID Value
    @Test
    void getDepartmentById_largeId() throws Exception{
        DepartmentResponseDTO dto = new DepartmentResponseDTO();
        dto.setId(Long.MAX_VALUE);

        when(departmentService.getDepartmentById(Long.MAX_VALUE)).thenReturn(dto);

        mockMvc.perform(get("/department/" + Long.MAX_VALUE))
                .andExpect(status().isOk());
    }

    //======================= UPDATE DEPARTMENT TEST =========================

    private DepartmentRequestDTO request;
    private DepartmentResponseDTO response;

    @BeforeEach
    void setupUPDATE(){
        request = new DepartmentRequestDTO();
        request.setName("IT");
        request.setDescription("Coding Filed");

        response = new DepartmentResponseDTO();
        response.setId(1L);
        response.setName("IT");
        response.setDescription("Coding Field");
    }

    //Success Case (Valid Update)
    @Test
    void UpdateDepartment_Success() throws  Exception{

        when(departmentService.UpdateDepartment(eq(1L), any()))
                .thenReturn(response);

        mockMvc.perform(put("/department/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                        .andExpect(status().isOk());

    }

    //Department Not Found (Service throws Exception)
    @Test
    void  UpdateDepartment_notFound() throws Exception{
        when(departmentService.UpdateDepartment(eq(1L) , any()))
                .thenThrow(new ResourceNotFoundException("Department Not Found"));

        mockMvc.perform(put("/department/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                        .andExpect(status().isNotFound());
    }

    //Invalid ID (Negative ID)
    @Test
    void UpdateDepartment_invalidId() throws Exception{


        mockMvc.perform(put("/department/-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                         .andExpect(status().isBadRequest());

    }

    //Empty Request Body
    @Test
    void UpdateDepartment_emptyBody() throws Exception{
        mockMvc.perform(put("/department/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                        .andExpect(status().isBadRequest());
    }

    //Invalid Json
    @Test
    void updateDepartment_invalidJson() throws Exception{
        mockMvc.perform(put("/department/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{Invalid json}"))
                          .andExpect(status().isBadRequest());

    }

    //Validation Fail (if @Valid used in DTO)
    @Test
    void updateDepartment_validationFail() throws Exception{
        request.setName("");


        mockMvc.perform(put("/department/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

    }

    //Null Request
    @Test
    void updateDepartment_nullRequest() throws Exception{

        mockMvc.perform(put("/department/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("null"))
                         .andExpect(status().isBadRequest());

    }

    //Service Throws Generic Exception
    @Test
    void updateDepartment_internalServerError() throws Exception{

        Mockito.when(departmentService.UpdateDepartment(eq(1L) , any()))
                .thenThrow(new RuntimeException("Server Error"));

        mockMvc.perform(put("/department/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                        .andExpect(status().isInternalServerError());

    }

    //Missing Content Type
    @Test
    void updateDepartment_missingContentType() throws Exception{
        mockMvc.perform(put("/department/1")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnsupportedMediaType());
    }

    //Large Input(Edge Case)
    @Test
    void updateDepartment_largeInput() throws Exception{
        request.setName("A".repeat(1000));

        Mockito.when(departmentService.UpdateDepartment(eq(1L) , any()))
                .thenReturn(new DepartmentResponseDTO());

        mockMvc.perform(put("/department/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                         .andExpect(status().isOk());

    }

    //============================= DELETE DEPARTMENT TEST ==============================

    //Success Code (Delete Successfully Run)
    @Test
    void deleteDepartment_SuccessCode() throws  Exception{
        doNothing().when(departmentService).deleteDepartment(1L);

        mockMvc.perform(delete("/department/1"))
                .andExpect(status().isNoContent());
    }

    //Not Found Case
    @Test
    void deleteDepartment_notFound() throws Exception{

        doThrow(new ResourceNotFoundException("Department Not Found"))
                .when(departmentService).deleteDepartment(1L);

        mockMvc.perform(delete("/department/1")).andExpect(status().isNotFound());
    }

    // INTERNAL SERVER ERROR (DB issue etc.)
    @Test
    void deleteDepartment_internalServerError() throws Exception{

        doThrow(new RuntimeException("DB Error"))
                .when(departmentService).deleteDepartment(1L);

        mockMvc.perform(delete("/department/1"))
                .andExpect(status().isInternalServerError());
    }

    //Invalid ID (Negative ID)
    @Test
    void deleteDepartment_invalidId() throws Exception{

        mockMvc.perform(delete("/department/-1"))
                .andExpect(status().isBadRequest());
    }

    //Invalid Path Variable
    @Test
    void deleteDepartment_invalidPathVariable() throws Exception{
        mockMvc.perform(delete("/department/abc"))
                .andExpect(status().isBadRequest());
    }

    //Null ID Case
    @Test
    void deleteDepartment_nullIdCase() throws Exception{

        mockMvc.perform(delete("/department/"))
                .andExpect(status().isNotFound());
    }
}

