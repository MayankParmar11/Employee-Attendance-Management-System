package com.Employees.Employees.Department;

import com.Employees.Employees.Department.DTO.DepartmentRequestDTO;
import com.Employees.Employees.Department.DTO.DepartmentResponseDTO;
import com.Employees.Employees.Department.Entity.Department;
import com.Employees.Employees.Department.Repository.DepartmentRepository;
import com.Employees.Employees.Department.Service.DepartmentServiceImp;
import com.Employees.Employees.Exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private DepartmentServiceImp departmentServiceImp;

    private DepartmentRequestDTO dto;
    private Department department;
    private Department savedDepartment;
    private DepartmentResponseDTO responseDTO;


    @BeforeEach
    void setUp() {
        dto = new DepartmentRequestDTO();
        dto.setName("IT");

        department = new Department();
        department.setName("IT");

        savedDepartment = new Department();
        savedDepartment.setId(1L);
        savedDepartment.setName("IT");

        responseDTO = new DepartmentResponseDTO();
        responseDTO.setId(1L);
        responseDTO.setName("IT");
    }

    @Test
    void createDepartment_success() {

        when(modelMapper.map(dto, Department.class)).thenReturn(department);
        when(departmentRepository.save(department)).thenReturn(savedDepartment);
        when(modelMapper.map(savedDepartment, DepartmentResponseDTO.class)).thenReturn(responseDTO);

        DepartmentResponseDTO result = departmentServiceImp.CreateDepartment(dto);

        assertNotNull(result);
        assertEquals("IT", result.getName());
        assertEquals(1L, result.getId());

        verify(departmentRepository).save(department);
    }

    @Test
    void createDepartment_nullDto() {

        assertThrows(IllegalArgumentException.class, () -> {
            departmentServiceImp.CreateDepartment(null);
        });
    }

    @Test
    void createDepartment_emptyName() {

        dto.setName("");

        when(modelMapper.map(dto, Department.class)).thenReturn(department);
        when(departmentRepository.save(department)).thenReturn(savedDepartment);
        when(modelMapper.map(savedDepartment, DepartmentResponseDTO.class)).thenReturn(responseDTO);

        DepartmentResponseDTO result = departmentServiceImp.CreateDepartment(dto);

        assertNotNull(result);
        verify(departmentRepository).save(department);
    }

    @Test
    void createDepartment_repositoryException() {

        when(modelMapper.map(dto, Department.class)).thenReturn(department);
        when(departmentRepository.save(department))
                .thenThrow(new RuntimeException("DB Error"));

        assertThrows(RuntimeException.class, () -> {
            departmentServiceImp.CreateDepartment(dto);
        });
    }


    @Test
    void createDepartment_mapperInputException() {

        when(modelMapper.map(dto, Department.class))
                .thenThrow(new RuntimeException("Mapping Error"));

        assertThrows(RuntimeException.class, () -> {
            departmentServiceImp.CreateDepartment(dto);
        });
    }


    @Test
    void createDepartment_mapperOutputException() {

        when(modelMapper.map(dto, Department.class)).thenReturn(department);
        when(departmentRepository.save(department)).thenReturn(savedDepartment);
        when(modelMapper.map(savedDepartment, DepartmentResponseDTO.class))
                .thenThrow(new RuntimeException("Mapping Error"));

        assertThrows(RuntimeException.class, () -> {
            departmentServiceImp.CreateDepartment(dto);
        });
    }


    @Test
    void createDepartment_verifyMapperCalls() {

        when(modelMapper.map(dto, Department.class)).thenReturn(department);
        when(departmentRepository.save(department)).thenReturn(savedDepartment);
        when(modelMapper.map(savedDepartment, DepartmentResponseDTO.class)).thenReturn(responseDTO);

        departmentServiceImp.CreateDepartment(dto);

        verify(modelMapper).map(dto, Department.class);
        verify(modelMapper).map(savedDepartment, DepartmentResponseDTO.class);
    }

    //========================= GET ALL DEPARTMENT TEST ==========================
    @Test
    void getAllDepartment_success_multipleData() {

        Department d1 = new Department();
        d1.setId(1L);
        d1.setName("HR");

        Department d2 = new Department();
        d2.setId(2L);
        d2.setName("IT");

        when(departmentRepository.findAll()).thenReturn(Arrays.asList(d1, d2));

        List<DepartmentResponseDTO> result = departmentServiceImp.getAllDepartment();

        assertEquals(2, result.size());
        assertEquals("HR", result.get(0).getName());
        assertEquals("IT", result.get(1).getName());
    }


    @Test
    void getAllDepartment_emptyList() {

        when(departmentRepository.findAll()).thenReturn(Collections.emptyList());

        List<DepartmentResponseDTO> result = departmentServiceImp.getAllDepartment();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getAllDepartment_singleData() {

        Department d1 = new Department();
        d1.setId(1L);
        d1.setName("Finance");

        when(departmentRepository.findAll()).thenReturn(List.of(d1));

        List<DepartmentResponseDTO> result = departmentServiceImp.getAllDepartment();

        assertEquals(1, result.size());
        assertEquals("Finance", result.get(0).getName());
    }

    @Test
    void getAllDepartment_verifyMapping() {

        Department d1 = new Department();
        d1.setId(10L);
        d1.setName("Admin");

        when(departmentRepository.findAll()).thenReturn(List.of(d1));

        List<DepartmentResponseDTO> result = departmentServiceImp.getAllDepartment();

        DepartmentResponseDTO dto = result.get(0);

        assertEquals(10L, dto.getId());
        assertEquals("Admin", dto.getName());
    }

    @Test
    void getAllDepartment_verifyRepositoryCall() {

        when(departmentRepository.findAll()).thenReturn(new ArrayList<>());

        departmentServiceImp.getAllDepartment();

        verify(departmentRepository, times(1)).findAll();
    }

    @Test
    void getAllDepartment_nullFields() {

        Department d1 = new Department();
        d1.setId(null);
        d1.setName(null);

        when(departmentRepository.findAll()).thenReturn(List.of(d1));

        List<DepartmentResponseDTO> result = departmentServiceImp.getAllDepartment();

        assertNull(result.get(0).getId());
        assertNull(result.get(0).getName());
    }

    @Test
    void getAllDepartment_repositoryThrowsException() {

        when(departmentRepository.findAll())
                .thenThrow(new RuntimeException("DB Error"));

        assertThrows(RuntimeException.class, () -> {
            departmentServiceImp.getAllDepartment();
        });
    }

    //============================== GET DEPARTMENT BY ID TEST ============================
    @Test
    void getDepartmentById_success() {

        Department department = new Department();
        department.setId(1L);
        department.setName("HR");

        DepartmentResponseDTO dto = new DepartmentResponseDTO();
        dto.setId(1L);
        dto.setName("HR");

        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(modelMapper.map(department, DepartmentResponseDTO.class)).thenReturn(dto);

        DepartmentResponseDTO result = departmentServiceImp.getDepartmentById(1L);

        assertNotNull(result);
        assertEquals("HR", result.getName());
    }

    @Test
    void getDepartmentById_notFound() {

        when(departmentRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> departmentServiceImp.getDepartmentById(1L)
        );

        assertEquals("Department Not Found with Id: 1", exception.getMessage());
    }

    @Test
    void getDepartmentById_verifyRepositoryCall() {

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(new Department()));

        when(modelMapper.map(any(), eq(DepartmentResponseDTO.class)))
                .thenReturn(new DepartmentResponseDTO());

        departmentServiceImp.getDepartmentById(1L);

        verify(departmentRepository, times(1)).findById(1L);
    }


    @Test
    void getDepartmentById_verifyModelMapper() {

        Department department = new Department();
        department.setId(2L);

        when(departmentRepository.findById(2L))
                .thenReturn(Optional.of(department));

        when(modelMapper.map(department, DepartmentResponseDTO.class))
                .thenReturn(new DepartmentResponseDTO());

        departmentServiceImp.getDepartmentById(2L);

        verify(modelMapper, times(1))
                .map(department, DepartmentResponseDTO.class);
    }


    @Test
    void getDepartmentById_nullId() {

        when(departmentRepository.findById(null))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            departmentServiceImp.getDepartmentById(null);
        });
    }

    @Test
    void getDepartmentById_repositoryThrowsException() {

        when(departmentRepository.findById(1L))
                .thenThrow(new RuntimeException("DB Error"));

        assertThrows(RuntimeException.class, () -> {
            departmentServiceImp.getDepartmentById(1L);
        });
    }

    @Test
    void getDepartmentById_modelMapperThrowsException() {

        Department department = new Department();
        department.setId(1L);

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        when(modelMapper.map(any(), eq(DepartmentResponseDTO.class)))
                .thenThrow(new RuntimeException("Mapping Error"));

        assertThrows(RuntimeException.class, () -> {
            departmentServiceImp.getDepartmentById(1L);
        });
    }

    //========================= UPDATE DEPARTMENT TEST =============================

    @BeforeEach
    void setup(){
        department = new Department();
        department.setId(1L);
        department.setName("IT");
        department.setDescription("Backend developer");


        dto = new DepartmentRequestDTO();
        dto.setName("IT");
        dto.setDescription("Backend developer");

        responseDTO = new DepartmentResponseDTO();
        responseDTO.setId(1L);
        responseDTO.setName("IT");
        responseDTO.setDescription("Backend developer");

    }

    @Test
    void updateDepartment_success() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(departmentRepository.save(any(Department.class))).thenReturn(department);
        when(modelMapper.map(department, DepartmentResponseDTO.class)).thenReturn(responseDTO);

        DepartmentResponseDTO result = departmentServiceImp.UpdateDepartment(1L, dto);

        assertNotNull(result);
        assertEquals("IT", result.getName());
        assertEquals("Backend developer", result.getDescription());

        verify(departmentRepository).findById(1L);
        verify(departmentRepository).save(department);
        verify(modelMapper).map(department, DepartmentResponseDTO.class);
    }

    @Test
    void updateDepartment_notFound() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> departmentServiceImp.UpdateDepartment(1L, dto)
        );


        assertEquals("Department Not Found With Id: 1", ex.getMessage());

        verify(departmentRepository).findById(1L);
        verify(departmentRepository, never()).save(any());
    }

    @Test
    void updateDepartment_nullDto() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));

        assertThrows(NullPointerException.class, () -> {
            departmentServiceImp.UpdateDepartment(1L, null);
        });

        verify(departmentRepository).findById(1L);
        verify(departmentRepository, never()).save(any());
    }
    @Test
    void updateDepartment_nullName() {
        dto.setName(null);

        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(departmentRepository.save(any())).thenReturn(department);
        when(modelMapper.map(any(), eq(DepartmentResponseDTO.class))).thenReturn(responseDTO);

        DepartmentResponseDTO result = departmentServiceImp.UpdateDepartment(1L, dto);

        assertNotNull(result);

        verify(departmentRepository).save(department);
    }

//NULL DESCRIPTION IN DTO
    @Test
    void updateDepartment_nullDescription() {
        dto.setDescription(null);

        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(departmentRepository.save(any())).thenReturn(department);
        when(modelMapper.map(any(), eq(DepartmentResponseDTO.class))).thenReturn(responseDTO);

        DepartmentResponseDTO result = departmentServiceImp.UpdateDepartment(1L, dto);

        assertNotNull(result);

        verify(departmentRepository).save(department);
    }

//BOTH NAME & DESCRIPTION NULL
    @Test
    void updateDepartment_allFieldsNull() {
        dto.setName(null);
        dto.setDescription(null);

        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(departmentRepository.save(any())).thenReturn(department);
        when(modelMapper.map(any(), eq(DepartmentResponseDTO.class))).thenReturn(responseDTO);

        DepartmentResponseDTO result = departmentServiceImp.UpdateDepartment(1L, dto);

        assertNotNull(result);
    }

//SAVE METHOD THROWS EXCEPTION
    @Test
    void updateDepartment_saveThrowsException() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(departmentRepository.save(any())).thenThrow(new RuntimeException("DB Error"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            departmentServiceImp.UpdateDepartment(1L, dto);
        });

        assertEquals("DB Error", ex.getMessage());
    }

// MODEL MAPPER THROWS EXCEPTION
    @Test
    void updateDepartment_modelMapperFails() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(departmentRepository.save(any())).thenReturn(department);
        when(modelMapper.map(any(), eq(DepartmentResponseDTO.class)))
                .thenThrow(new RuntimeException("Mapping Error"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            departmentServiceImp.UpdateDepartment(1L, dto);
        });

        assertEquals("Mapping Error", ex.getMessage());
    }

// VERIFY DATA UPDATED PROPERLY
    @Test
    void updateDepartment_verifyEntityUpdated() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(departmentRepository.save(any())).thenReturn(department);
        when(modelMapper.map(any(), eq(DepartmentResponseDTO.class))).thenReturn(responseDTO);

        departmentServiceImp.UpdateDepartment(1L, dto);

        assertEquals("IT", department.getName());
        assertEquals("Backend developer", department.getDescription());
    }

    //========================== DELETE DEPARTMENT TEST ==============================
    @BeforeEach
    void setupDelete(){
        department = new Department();
        department.setId(1L);
        department.setName("IT Field");
        department.setDescription("JAVA Backend Developer");
    }

    @Test
    void deleteDepartment_success() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));

        departmentServiceImp.deleteDepartment(1L);

        verify(departmentRepository).findById(1L);
        verify(departmentRepository).delete(department);
    }

    @Test
    void deleteDepartment_notFound() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> departmentServiceImp.deleteDepartment(1L)
        );

        assertEquals("Department Not Found With Id: 1", ex.getMessage());

        verify(departmentRepository).findById(1L);
        verify(departmentRepository, never()).delete(any());
    }

    @Test
    void deleteDepartment_nullId(){
        assertThrows(ResourceNotFoundException.class , () -> {
            departmentServiceImp.deleteDepartment(null);
        });

        verify(departmentRepository , never()).delete(any());
    }

    @Test
    void deleteDepartment_DeleteThrowException() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));

        doThrow(new RuntimeException("DB Error"))
                .when(departmentRepository).delete(department);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            departmentServiceImp.deleteDepartment(1L);
        });

        assertEquals("DB Error", ex.getMessage());
    }


}
