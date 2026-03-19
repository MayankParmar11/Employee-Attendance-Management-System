package com.Employees.Employees.Designation;

import com.Employees.Employees.Designation.DTO.DesignationRequestDTO;
import com.Employees.Employees.Designation.DTO.DesignationResponseDTO;
import com.Employees.Employees.Designation.Entity.Designation;
import com.Employees.Employees.Designation.Repository.DesignationRepository;
import com.Employees.Employees.Designation.Service.DesignationService;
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
public class DesignationServiceTest {
    @Mock
    private DesignationRepository designationRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private DesignationService designationService;

    @Mock
    private Designation designation;
    private DesignationRequestDTO requestDTO;
    private DesignationResponseDTO responseDTO;

    @Test
    void createDesignation_success() {
        // Arrange
        DesignationRequestDTO request = new DesignationRequestDTO();
        request.setName("Manager");

        Designation designation = new Designation();
        designation.setName("Manager");

        Designation saved = new Designation();
        saved.setId(1L);
        saved.setName("Manager");

        DesignationResponseDTO response = new DesignationResponseDTO();
        response.setId(1L);
        response.setName("Manager");

        when(modelMapper.map(request, Designation.class)).thenReturn(designation);
        when(designationRepository.save(designation)).thenReturn(saved);
        when(modelMapper.map(saved, DesignationResponseDTO.class)).thenReturn(response);

        // Act
        DesignationResponseDTO result = designationService.CreateDesignation(request);

        // Assert
        assertNotNull(result);
        assertEquals("Manager", result.getName());

        verify(designationRepository, times(1)).save(designation);
    }

    @Test
    void createDesignation_nullInput() {

        assertThrows(IllegalArgumentException.class, () -> {
            designationService.CreateDesignation(null);
        });
    }

    @Test
    void createDesignation_mapperFails_onRequestToEntity() {

        DesignationRequestDTO request = new DesignationRequestDTO();

        when(modelMapper.map(request, Designation.class))
                .thenThrow(new RuntimeException("Mapping error"));

        assertThrows(RuntimeException.class, () -> {
            designationService.CreateDesignation(request);
        });
    }

    @Test
    void createDesignation_repositoryFails() {

        DesignationRequestDTO request = new DesignationRequestDTO();
        Designation designation = new Designation();

        when(modelMapper.map(request, Designation.class)).thenReturn(designation);
        when(designationRepository.save(designation))
                .thenThrow(new RuntimeException("DB error"));

        assertThrows(RuntimeException.class, () -> {
            designationService.CreateDesignation(request);
        });
    }

    @Test
    void createDesignation_mapperFails_onEntityToResponse() {

        DesignationRequestDTO request = new DesignationRequestDTO();
        Designation designation = new Designation();
        Designation saved = new Designation();

        when(modelMapper.map(request, Designation.class)).thenReturn(designation);
        when(designationRepository.save(designation)).thenReturn(saved);
        when(modelMapper.map(saved, DesignationResponseDTO.class))
                .thenThrow(new RuntimeException("Mapping error"));

        assertThrows(RuntimeException.class, () -> {
            designationService.CreateDesignation(request);
        });
    }

    @Test
    void createDesignation_emptyDTO() {

        DesignationRequestDTO request = new DesignationRequestDTO();

        Designation designation = new Designation();
        Designation saved = new Designation();
        DesignationResponseDTO response = new DesignationResponseDTO();

        when(modelMapper.map(request, Designation.class)).thenReturn(designation);
        when(designationRepository.save(designation)).thenReturn(saved);
        when(modelMapper.map(saved, DesignationResponseDTO.class)).thenReturn(response);

        DesignationResponseDTO result = designationService.CreateDesignation(request);

        assertNotNull(result);
    }

    @Test
    void createDesignation_verifyFlow() {

        DesignationRequestDTO request = new DesignationRequestDTO();
        Designation designation = new Designation();
        Designation saved = new Designation();
        DesignationResponseDTO response = new DesignationResponseDTO();

        when(modelMapper.map(request, Designation.class)).thenReturn(designation);
        when(designationRepository.save(designation)).thenReturn(saved);
        when(modelMapper.map(saved, DesignationResponseDTO.class)).thenReturn(response);

        designationService.CreateDesignation(request);

        verify(modelMapper).map(request, Designation.class);
        verify(designationRepository).save(designation);
        verify(modelMapper).map(saved, DesignationResponseDTO.class);
    }

    @Test
    void getAll_success_multipleRecords() {

        // Arrange
        Designation d1 = new Designation();
        Designation d2 = new Designation();

        d1.setId(1L);
        d1.setName("Manager");

        d2.setId(2L);
        d2.setName("HR");

        List<Designation> mockList = Arrays.asList(d1, d2);

        when(designationRepository.findAll()).thenReturn(mockList);

        // Act
        List<DesignationResponseDTO> result = designationService.getAll();

        // Assert
        assertEquals(2, result.size());
        assertEquals("Manager", result.get(0).getName());
        assertEquals("HR", result.get(1).getName());

        verify(designationRepository, times(1)).findAll();
    }

    @Test
    void getAll_emptyList() {

        when(designationRepository.findAll()).thenReturn(Collections.emptyList());

        List<DesignationResponseDTO> result = designationService.getAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(designationRepository).findAll();
    }

    @Test
    void getAll_nullFromRepository() {

        when(designationRepository.findAll()).thenReturn(null);

        assertThrows(NullPointerException.class, () -> {
            designationService.getAll();
        });
    }

    @Test
    void getAll_repositoryThrowsException() {

        when(designationRepository.findAll())
                .thenThrow(new RuntimeException("DB error"));

        assertThrows(RuntimeException.class, () -> {
            designationService.getAll();
        });
    }

    @Test
    void getAll_withNullFields() {

        Designation d1 = new Designation();
        d1.setId(null);
        d1.setName(null);

        when(designationRepository.findAll()).thenReturn(List.of(d1));

        List<DesignationResponseDTO> result = designationService.getAll();

        assertEquals(1, result.size());
        assertNull(result.get(0).getId());
        assertNull(result.get(0).getName());
    }

    @Test
    void getAll_verifyRepositoryCall() {

        when(designationRepository.findAll()).thenReturn(new ArrayList<>());

        designationService.getAll();

        verify(designationRepository, times(1)).findAll();
        verifyNoMoreInteractions(designationRepository);
    }

    @Test
    void testGetById_Success() {

        Long id = 1L;

        Designation designation = new Designation();
        designation.setId(id);
        designation.setName("Manager");

        when(designationRepository.findById(id))
                .thenReturn(Optional.of(designation));

        DesignationResponseDTO result = designationService.getById(id);

        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("Manager", result.getName());

        verify(designationRepository, times(1)).findById(id);
    }

    @Test
    void testGetById_NotFound() {

        Long id = 2L;

        when(designationRepository.findById(id))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> designationService.getById(id)
        );

        assertEquals("Designation Not Found With id: " + id, exception.getMessage());

        verify(designationRepository, times(1)).findById(id);
    }

    @Test
    void testGetById_NullId() {

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> designationService.getById(null)
        );

        // optional (depends on behavior)
    }

    @Test
    void testGetById_NullId_ShouldThrowIllegalArgument() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> designationService.getById(null)
        );

        assertEquals("Id cannot be null", exception.getMessage());
    }

    @Test
    void testGetById_RepositoryThrowsException() {

        Long id = 1L;

        when(designationRepository.findById(id))
                .thenThrow(new RuntimeException("Database error"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> designationService.getById(id)
        );

        assertEquals("Database error", exception.getMessage());
    }

    @BeforeEach
    void setUp() {
        designation = new Designation();
        designation.setId(1L);
        designation.setName("Developer");

        requestDTO = new DesignationRequestDTO();
        requestDTO.setName("Senior Developer");

        responseDTO = new DesignationResponseDTO();
        responseDTO.setId(1L);
        responseDTO.setName("Senior Developer");
    }


    @Test
    void testUpdateDesignation_Success() {

        when(designationRepository.findById(1L)).thenReturn(Optional.of(designation));
        when(designationRepository.save(any(Designation.class))).thenReturn(designation);
        when(modelMapper.map(any(Designation.class), eq(DesignationResponseDTO.class)))
                .thenReturn(responseDTO);

        DesignationResponseDTO result = designationService.updateDesignation(1L, requestDTO);

        assertNotNull(result);
        assertEquals("Senior Developer", result.getName());

        verify(designationRepository).findById(1L);
        verify(designationRepository).save(designation);
        verify(modelMapper).map(designation, DesignationResponseDTO.class);
    }

    // NOT FOUND CASE
    @Test
    void testUpdateDesignation_NotFound() {

        when(designationRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> designationService.updateDesignation(1L, requestDTO)
        );

        assertEquals("Designation Not Found with id: 1", exception.getMessage());

        verify(designationRepository).findById(1L);
        verify(designationRepository, never()).save(any());
    }

    // NULL ID CASE
    @Test
    void testUpdateDesignation_NullId() {

        assertThrows(IllegalArgumentException.class, () -> {
            designationService.updateDesignation(null, requestDTO);
        });

        verify(designationRepository, never()).findById(any());
    }

    @Test
    void testUpdateDesignation_NullDTO() {

        assertThrows(IllegalArgumentException.class, () -> {
            designationService.updateDesignation(1L, null);
        });

        verify(designationRepository, never()).findById(any());
    }

    // DTO NAME NULL CASE
    @Test
    void testUpdateDesignation_DTONullName() {

        requestDTO.setName(null);

        when(designationRepository.findById(1L)).thenReturn(Optional.of(designation));
        when(designationRepository.save(any())).thenReturn(designation);
        when(modelMapper.map(any(), eq(DesignationResponseDTO.class)))
                .thenReturn(responseDTO);

        DesignationResponseDTO result = designationService.updateDesignation(1L, requestDTO);

        assertNotNull(result);

        verify(designationRepository).save(designation);
    }

    // VERIFY NAME UPDATED IN ENTITY
    @Test
    void testUpdateDesignation_NameUpdatedCorrectly() {

        when(designationRepository.findById(1L)).thenReturn(Optional.of(designation));
        when(designationRepository.save(any())).thenReturn(designation);
        when(modelMapper.map(any(), eq(DesignationResponseDTO.class)))
                .thenReturn(responseDTO);

        designationService.updateDesignation(1L, requestDTO);

        assertEquals("Senior Developer", designation.getName());
    }

    //  VERIFY SAVE CALLED ONCE
    @Test
    void testUpdateDesignation_SaveCalledOnce() {

        when(designationRepository.findById(1L)).thenReturn(Optional.of(designation));
        when(designationRepository.save(any())).thenReturn(designation);
        when(modelMapper.map(any(), eq(DesignationResponseDTO.class)))
                .thenReturn(responseDTO);

        designationService.updateDesignation(1L, requestDTO);

        verify(designationRepository, times(1)).save(any());
    }

    @BeforeEach
    void setUpDelete() {
        designation = new Designation();
        designation.setId(1L);
        designation.setName("Developer");
    }

    @Test
    void testDelete_Success() {

        when(designationRepository.findById(1L)).thenReturn(Optional.of(designation));

        designationService.delete(1L);

        verify(designationRepository).findById(1L);
        verify(designationRepository).delete(designation);
    }


    @Test
    void testDelete_NotFound() {

        when(designationRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> designationService.delete(1L)
        );

        assertEquals("Designation Not Found with id: 1", exception.getMessage());

        verify(designationRepository).findById(1L);
        verify(designationRepository, never()).delete(any());
    }


    @Test
    void testDelete_NullId() {

        assertThrows(IllegalArgumentException.class, () -> {
            designationService.delete(null);
        });

        verify(designationRepository, never()).findById(any());
        verify(designationRepository, never()).delete(any());
    }


    @Test
    void testDelete_DeleteCalledOnce() {

        when(designationRepository.findById(1L)).thenReturn(Optional.of(designation));

        designationService.delete(1L);

        verify(designationRepository, times(1)).delete(designation);
    }


    @Test
    void testDelete_FindByIdCalledOnce() {

        when(designationRepository.findById(1L)).thenReturn(Optional.of(designation));

        designationService.delete(1L);

        verify(designationRepository, times(1)).findById(1L);
    }
}
