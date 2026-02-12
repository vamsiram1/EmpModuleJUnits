package com.employee.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.employee.dto.AdvancedEmployeeSearchRequestDTO;
import com.employee.dto.AdvancedEmployeeListSearchRequestDTO;
import com.employee.dto.EmployeeSearchRequestDTO;
import com.employee.dto.EmployeeSearchResponseDTO;
import com.employee.repository.EmployeeRepository;

@ExtendWith(MockitoExtension.class)
class EmployeeSearchServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeSearchService employeeSearchService;

    private Pageable pageable;
    private EmployeeSearchResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        pageable = PageRequest.of(0, 50);
        responseDTO = new EmployeeSearchResponseDTO();
        responseDTO.setEmpId(1);
        responseDTO.setEmpName("John Doe");
    }

    // --- searchEmployees Tests ---

    @Test
    void testSearchEmployees_MissingPayrollId() {
        EmployeeSearchRequestDTO request = new EmployeeSearchRequestDTO();
        request.setPayrollId(null);
        
        assertThrows(IllegalArgumentException.class, () -> employeeSearchService.searchEmployees(request, pageable));
    }

    @Test
    void testSearchEmployees_EmptyPayrollId() {
        EmployeeSearchRequestDTO request = new EmployeeSearchRequestDTO();
        request.setPayrollId(" ");
        
        assertThrows(IllegalArgumentException.class, () -> employeeSearchService.searchEmployees(request, pageable));
    }

    @Test
    void testSearchEmployees_MissingOtherFilters() {
        EmployeeSearchRequestDTO request = new EmployeeSearchRequestDTO();
        request.setPayrollId("PR123");
        // All others null or empty
        
        assertThrows(IllegalArgumentException.class, () -> employeeSearchService.searchEmployees(request, pageable));
    }

    @Test
    void testSearchEmployees_Success() {
        EmployeeSearchRequestDTO request = new EmployeeSearchRequestDTO();
        request.setPayrollId("PR123");
        request.setCityId(1);
        
        List<EmployeeSearchResponseDTO> list = new ArrayList<>();
        list.add(responseDTO);
        Page<EmployeeSearchResponseDTO> page = new PageImpl<>(list);

        when(employeeRepository.searchEmployeesDynamic(eq(request), eq(pageable))).thenReturn(page);

        List<EmployeeSearchResponseDTO> results = employeeSearchService.searchEmployees(request, pageable);

        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("John Doe", results.get(0).getEmpName());
    }

    // --- advancedSearchEmployees Tests ---

    @Test
    void testAdvancedSearchEmployees_MissingPayrollId() {
        AdvancedEmployeeSearchRequestDTO request = new AdvancedEmployeeSearchRequestDTO();
        request.setPayrollId(null);
        
        assertThrows(IllegalArgumentException.class, () -> employeeSearchService.advancedSearchEmployees(request, pageable));
    }

    @Test
    void testAdvancedSearchEmployees_NoOtherFilter() {
        AdvancedEmployeeSearchRequestDTO request = new AdvancedEmployeeSearchRequestDTO();
        request.setPayrollId("PR123");
        // All other filter fields are null
        
        assertThrows(IllegalArgumentException.class, () -> employeeSearchService.advancedSearchEmployees(request, pageable));
    }

    @Test
    void testAdvancedSearchEmployees_Success() {
        AdvancedEmployeeSearchRequestDTO request = new AdvancedEmployeeSearchRequestDTO();
        request.setPayrollId("PR123");
        request.setDepartmentId(1);
        
        List<EmployeeSearchResponseDTO> list = new ArrayList<>();
        list.add(responseDTO);
        Page<EmployeeSearchResponseDTO> page = new PageImpl<>(list);

        when(employeeRepository.searchEmployeesAdvancedDynamic(eq(request), eq(pageable))).thenReturn(page);

        List<EmployeeSearchResponseDTO> results = employeeSearchService.advancedSearchEmployees(request, pageable);

        assertNotNull(results);
        assertEquals(1, results.size());
    }

    // --- advancedListSearchEmployees Tests ---

    @Test
    void testAdvancedListSearchEmployees_NoFilter() {
        AdvancedEmployeeListSearchRequestDTO request = new AdvancedEmployeeListSearchRequestDTO();
        // All filters null
        
        assertThrows(IllegalArgumentException.class, () -> employeeSearchService.advancedListSearchEmployees(request, pageable));
    }

    @Test
    void testAdvancedListSearchEmployees_Success() {
        AdvancedEmployeeListSearchRequestDTO request = new AdvancedEmployeeListSearchRequestDTO();
        request.setPayrollId("PR123");
        
        List<EmployeeSearchResponseDTO> list = new ArrayList<>();
        list.add(responseDTO);
        Page<EmployeeSearchResponseDTO> page = new PageImpl<>(list);

        when(employeeRepository.searchEmployeesAdvancedListDynamic(eq(request), eq(pageable))).thenReturn(page);

        List<EmployeeSearchResponseDTO> results = employeeSearchService.advancedListSearchEmployees(request, pageable);

        assertNotNull(results);
        assertEquals(1, results.size());
    }

    // --- searchEmployeesList Tests ---

    @Test
    void testSearchEmployeesList_NoFilter() {
        EmployeeSearchRequestDTO request = new EmployeeSearchRequestDTO();
        
        assertThrows(IllegalArgumentException.class, () -> employeeSearchService.searchEmployeesList(request, pageable));
    }

    @Test
    void testSearchEmployeesList_Success() {
        EmployeeSearchRequestDTO request = new EmployeeSearchRequestDTO();
        request.setCampusId(1);
        
        List<EmployeeSearchResponseDTO> list = new ArrayList<>();
        list.add(responseDTO);
        Page<EmployeeSearchResponseDTO> page = new PageImpl<>(list);

        when(employeeRepository.searchEmployeesListDynamic(eq(request), eq(pageable))).thenReturn(page);

        List<EmployeeSearchResponseDTO> results = employeeSearchService.searchEmployeesList(request, pageable);

        assertNotNull(results);
        assertEquals(1, results.size());
    }

    // --- searchEmployees Success Variations ---

    @Test
    void testSearchEmployees_EmployeeTypeIdFilter_Success() {
        EmployeeSearchRequestDTO request = new EmployeeSearchRequestDTO();
        request.setPayrollId("PR123");
        request.setEmployeeTypeId(1);
        Page<EmployeeSearchResponseDTO> page = new PageImpl<>(new ArrayList<>());
        when(employeeRepository.searchEmployeesDynamic(any(), any())).thenReturn(page);
        assertDoesNotThrow(() -> employeeSearchService.searchEmployees(request, pageable));
    }

    @Test
    void testSearchEmployees_CampusIdFilter_Success() {
        EmployeeSearchRequestDTO request = new EmployeeSearchRequestDTO();
        request.setPayrollId("PR123");
        request.setCampusId(1);
        Page<EmployeeSearchResponseDTO> page = new PageImpl<>(new ArrayList<>());
        when(employeeRepository.searchEmployeesDynamic(any(), any())).thenReturn(page);
        assertDoesNotThrow(() -> employeeSearchService.searchEmployees(request, pageable));
    }

    // --- advancedSearchEmployees Success Variations ---

    @Test
    void testAdvancedSearchEmployees_FiltersSuccess() {
        AdvancedEmployeeSearchRequestDTO request = new AdvancedEmployeeSearchRequestDTO();
        request.setPayrollId("PR123");
        
        Page<EmployeeSearchResponseDTO> page = new PageImpl<>(new ArrayList<>());
        when(employeeRepository.searchEmployeesAdvancedDynamic(any(), any())).thenReturn(page);

        // Test CityId
        request.setCityId(1);
        assertDoesNotThrow(() -> employeeSearchService.advancedSearchEmployees(request, pageable));
        
        // Test StateId
        request.setCityId(null);
        request.setStateId(1);
        assertDoesNotThrow(() -> employeeSearchService.advancedSearchEmployees(request, pageable));

        // Test CampusId
        request.setStateId(null);
        request.setCampusId(1);
        assertDoesNotThrow(() -> employeeSearchService.advancedSearchEmployees(request, pageable));

        // Test EmployeeTypeId
        request.setCampusId(null);
        request.setEmployeeTypeId(1);
        assertDoesNotThrow(() -> employeeSearchService.advancedSearchEmployees(request, pageable));

        // Test CmpsCategory
        request.setEmployeeTypeId(null);
        request.setCmpsCategory("Main");
        assertDoesNotThrow(() -> employeeSearchService.advancedSearchEmployees(request, pageable));
    }

    // --- advancedListSearchEmployees Success Variations ---

    @Test
    void testAdvancedListSearchEmployees_FiltersSuccess() {
        com.employee.dto.AdvancedEmployeeListSearchRequestDTO request = new com.employee.dto.AdvancedEmployeeListSearchRequestDTO();
        Page<EmployeeSearchResponseDTO> page = new PageImpl<>(new ArrayList<>());
        when(employeeRepository.searchEmployeesAdvancedListDynamic(any(), any())).thenReturn(page);

        request.setStateId(1);
        assertDoesNotThrow(() -> employeeSearchService.advancedListSearchEmployees(request, pageable));

        request.setStateId(null); request.setCityId(1);
        assertDoesNotThrow(() -> employeeSearchService.advancedListSearchEmployees(request, pageable));

        request.setCityId(null); request.setCampusId("1");
        assertDoesNotThrow(() -> employeeSearchService.advancedListSearchEmployees(request, pageable));

        request.setCampusId(null); request.setEmployeeTypeId(1);
        assertDoesNotThrow(() -> employeeSearchService.advancedListSearchEmployees(request, pageable));

        request.setEmployeeTypeId(null); request.setDepartmentId(1);
        assertDoesNotThrow(() -> employeeSearchService.advancedListSearchEmployees(request, pageable));
    }

    // --- searchEmployeesList Success Variations ---

    @Test
    void testSearchEmployeesList_FiltersSuccess() {
        EmployeeSearchRequestDTO request = new EmployeeSearchRequestDTO();
        Page<EmployeeSearchResponseDTO> page = new PageImpl<>(new ArrayList<>());
        when(employeeRepository.searchEmployeesListDynamic(any(), any())).thenReturn(page);

        request.setCityId(1);
        assertDoesNotThrow(() -> employeeSearchService.searchEmployeesList(request, pageable));

        request.setCityId(null); request.setEmployeeTypeId(1);
        assertDoesNotThrow(() -> employeeSearchService.searchEmployeesList(request, pageable));

        request.setEmployeeTypeId(null); request.setCmpsCategory("Main");
        assertDoesNotThrow(() -> employeeSearchService.searchEmployeesList(request, pageable));

        request.setCmpsCategory(null); request.setPayrollId("PR123");
        assertDoesNotThrow(() -> employeeSearchService.searchEmployeesList(request, pageable));
    }
}
