package com.employee.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.employee.dto.EmpRecentSearchDTO;
import com.employee.entity.EmpRecentSearch;
import com.employee.entity.Employee;
import com.employee.repository.EmpRecentSearchRepository;
import com.employee.repository.EmployeeRepository;

@ExtendWith(MockitoExtension.class)
class EmpRecentSearchServiceTest {

    @Mock
    private EmpRecentSearchRepository empRecentSearchRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmpRecentSearchService empRecentSearchService;

    private EmpRecentSearchDTO dto;
    private Employee loginEmployee;
    private Employee searchEmployee;

    @BeforeEach
    void setUp() {
        dto = new EmpRecentSearchDTO();
        dto.setLogInEmpId(101);
        dto.setEmpId(201);
        dto.setEmpName("John Doe");
        dto.setPayrollId("PR123");
        dto.setTempPayrollId("TP123");
        dto.setDepartmentName("Engineering");
        dto.setJoinType("Permanent");
        dto.setLevelName("L1");
        dto.setPhotoPath("/path/to/photo");
        dto.setCreatedBy(1); // Changed from "Admin" to Integer

        loginEmployee = new Employee();
        loginEmployee.setEmp_id(101);

        searchEmployee = new Employee();
        searchEmployee.setEmp_id(201);
    }

    @Test
    void testSaveRecentSearch_NewRecord() {
        when(empRecentSearchRepository.findTopByLogInEmployee_EmpIdAndEmployee_EmpIdOrderByLogInDesc(101, 201))
                .thenReturn(Optional.empty());
        when(employeeRepository.getReferenceById(101)).thenReturn(loginEmployee);
        when(employeeRepository.getReferenceById(201)).thenReturn(searchEmployee);

        empRecentSearchService.saveRecentSearch(dto);

        verify(empRecentSearchRepository, times(1)).save(any(EmpRecentSearch.class));
    }

    @Test
    void testSaveRecentSearch_ExistingRecord() {
        EmpRecentSearch existingEntity = new EmpRecentSearch();
        existingEntity.setLogInEmployee(loginEmployee);
        existingEntity.setEmployee(searchEmployee);

        when(empRecentSearchRepository.findTopByLogInEmployee_EmpIdAndEmployee_EmpIdOrderByLogInDesc(101, 201))
                .thenReturn(Optional.of(existingEntity));

        empRecentSearchService.saveRecentSearch(dto);

        assertEquals("Engineering", existingEntity.getDepartmentName());
        assertEquals("L1", existingEntity.getLevelName());
        assertEquals(1, existingEntity.getUpdatedBy()); // Verify updatedBy is set from createdBy
        verify(empRecentSearchRepository, times(1)).save(existingEntity);
    }

    @Test
    void testSaveRecentSearch_NullIds() {
        dto.setLogInEmpId(null);
        dto.setEmpId(null);

        empRecentSearchService.saveRecentSearch(dto);

        verify(empRecentSearchRepository, times(1)).save(any(EmpRecentSearch.class));
        verify(empRecentSearchRepository, never()).findTopByLogInEmployee_EmpIdAndEmployee_EmpIdOrderByLogInDesc(anyInt(), anyInt());
    }

    @Test
    void testSaveRecentSearch_CleanseStringBranches() {
        dto.setEmpName(" string "); // Should be cleansed to null
        dto.setPayrollId(null);      // Should stay null
        dto.setTempPayrollId(" TP123 "); // Should be trimmed

        lenient().when(empRecentSearchRepository.findTopByLogInEmployee_EmpIdAndEmployee_EmpIdOrderByLogInDesc(anyInt(), anyInt()))
                .thenReturn(Optional.empty());

        empRecentSearchService.saveRecentSearch(dto);

        verify(empRecentSearchRepository).save(argThat(entity -> 
            entity.getEmpName() == null &&
            entity.getPayrollId() == null &&
            "TP123".equals(entity.getTempPayrollId())
        ));
    }

    @Test
    void testUpdateFinalLogout() {
        empRecentSearchService.updateFinalLogout(101);
        verify(empRecentSearchRepository, times(1)).updateLogOutTimeForPendingRecords(eq(101), any(LocalDateTime.class));
    }

    @Test
    void testGetRecentSearches() {
        EmpRecentSearch entity = new EmpRecentSearch();
        entity.setEmpRecentSearchId(1);
        entity.setLogInEmployee(loginEmployee);
        entity.setEmployee(searchEmployee);
        entity.setEmpName("John Doe");

        when(empRecentSearchRepository.findByLogInEmployee_EmpIdOrderByLogInDesc(101))
                .thenReturn(Arrays.asList(entity));

        List<EmpRecentSearchDTO> result = empRecentSearchService.getRecentSearches(101);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getEmpName());
        assertEquals(101, result.get(0).getLogInEmpId());
        assertEquals(201, result.get(0).getEmpId());
    }

    @Test
    void testGetRecentSearches_NullEmployeesInEntity() {
        EmpRecentSearch entity = new EmpRecentSearch();
        entity.setLogInEmployee(null);
        entity.setEmployee(null);

        when(empRecentSearchRepository.findByLogInEmployee_EmpIdOrderByLogInDesc(101))
                .thenReturn(Arrays.asList(entity));

        List<EmpRecentSearchDTO> result = empRecentSearchService.getRecentSearches(101);

        assertNotNull(result);
        assertNull(result.get(0).getLogInEmpId());
        assertNull(result.get(0).getEmpId());
    }
}
