package com.employee.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.employee.dto.CampusEmployeeDTO;
import com.employee.dto.EmployeeLocationDTO;
import com.employee.entity.Campus;
import com.employee.entity.CampusEmployee;
import com.employee.entity.City;
import com.employee.entity.Employee;
import com.employee.entity.SharedEmployee;
import com.employee.entity.State;
import com.employee.exception.ResourceNotFoundException;
import com.employee.repository.CampusEmployeeRepository;
import com.employee.repository.CampusRepository;
import com.employee.repository.EmployeeRepository;
import com.employee.repository.SharedEmployeeRepository;

@ExtendWith(MockitoExtension.class)
public class CampusEmployeeServiceTest {

    @Mock
    private CampusEmployeeRepository campusEmployeeRepository;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private CampusRepository campusRepository;
    @Mock
    private SharedEmployeeRepository sharedEmployeeRepository;

    @InjectMocks
    private CampusEmployeeService campusEmployeeService;

    @BeforeEach
    void setUp() {
    }

    @Test
    void testAssignCampusesToEmployee_NullList() {
        assertThrows(IllegalArgumentException.class, () -> {
            campusEmployeeService.assignCampusesToEmployee(null);
        });
    }

    @Test
    void testAssignCampusesToEmployee_EmptyList() {
        assertThrows(IllegalArgumentException.class, () -> {
            campusEmployeeService.assignCampusesToEmployee(new ArrayList<>());
        });
    }

    @Test
    void testAssignCampusesToEmployee_EmployeeNotFound() {
        List<CampusEmployeeDTO> dtos = new ArrayList<>();
        CampusEmployeeDTO dto = new CampusEmployeeDTO();
        dto.setPayrollId("EMP001");
        dtos.add(dto);

        lenient().when(employeeRepository.findByPayrollId("EMP001")).thenReturn(Optional.empty());
        lenient().when(employeeRepository.findByTempPayrollId("EMP001")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            campusEmployeeService.assignCampusesToEmployee(dtos);
        });
    }

    @Test
    void testAssignCampusesToEmployee_CampusNotFound() {
        List<CampusEmployeeDTO> dtos = new ArrayList<>();
        CampusEmployeeDTO dto = new CampusEmployeeDTO();
        dto.setPayrollId("EMP001");
        dto.setCmpsId(1);
        dtos.add(dto);

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setPayRollId("EMP001");

        lenient().when(employeeRepository.findByPayrollId("EMP001")).thenReturn(Optional.of(employee));
        lenient().when(campusRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            campusEmployeeService.assignCampusesToEmployee(dtos);
        });
    }

    @Test
    void testAssignCampusesToEmployee_NewAssignment() {
        List<CampusEmployeeDTO> dtos = new ArrayList<>();
        CampusEmployeeDTO dto = new CampusEmployeeDTO();
        dto.setPayrollId("EMP001");
        dto.setCmpsId(1);
        dto.setRoleId(1);
        dto.setAttendanceStatus(1);
        dto.setCreatedBy(1);
        dtos.add(dto);

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setPayRollId("EMP001");
        Campus campus = new Campus();
        campus.setCampusId(1);

        lenient().when(employeeRepository.findByPayrollId("EMP001")).thenReturn(Optional.of(employee));
        lenient().when(campusRepository.findById(1)).thenReturn(Optional.of(campus));
        lenient().when(campusEmployeeRepository.findByEmpIdAndCmpsId(1, 1)).thenReturn(new ArrayList<>());
        
        CampusEmployee savedEntity = new CampusEmployee();
        savedEntity.setCmpsEmployeeId(100);
        savedEntity.setEmpId(employee);
        savedEntity.setCmpsId(campus);
        savedEntity.setRoleId(1);
        savedEntity.setAttendanceStatus(1);
        savedEntity.setIsActive(1);
        savedEntity.setCreatedBy(1);

        lenient().when(campusEmployeeRepository.save(any(CampusEmployee.class))).thenReturn(savedEntity);

        List<CampusEmployeeDTO> result = campusEmployeeService.assignCampusesToEmployee(dtos);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("EMP001", result.get(0).getPayrollId());
    }

    @Test
    void testAssignCampusesToEmployee_ExistingAssignment() {
        List<CampusEmployeeDTO> dtos = new ArrayList<>();
        CampusEmployeeDTO dto = new CampusEmployeeDTO();
        dto.setPayrollId("EMP001");
        dto.setCmpsId(1);
        dto.setUpdatedBy(1);
        dtos.add(dto);

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setPayRollId("EMP001");
        Campus campus = new Campus();
        campus.setCampusId(1);

        lenient().when(employeeRepository.findByPayrollId("EMP001")).thenReturn(Optional.of(employee));
        lenient().when(campusRepository.findById(1)).thenReturn(Optional.of(campus));
        
        CampusEmployee existingEntity = new CampusEmployee();
        existingEntity.setCmpsEmployeeId(100);
        existingEntity.setEmpId(employee);
        existingEntity.setCmpsId(campus);

        lenient().when(campusEmployeeRepository.findByEmpIdAndCmpsId(1, 1)).thenReturn(List.of(existingEntity));
        lenient().when(campusEmployeeRepository.save(any(CampusEmployee.class))).thenReturn(existingEntity);

        List<CampusEmployeeDTO> result = campusEmployeeService.assignCampusesToEmployee(dtos);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testUnassignCampusesFromEmployee_NullList() {
        assertThrows(IllegalArgumentException.class, () -> {
            campusEmployeeService.unassignCampusesFromEmployee(null);
        });
    }

    @Test
    void testUnassignCampusesFromEmployee_Success() {
        List<CampusEmployeeDTO> dtos = new ArrayList<>();
        CampusEmployeeDTO dto = new CampusEmployeeDTO();
        dto.setPayrollId("EMP001");
        dto.setCmpsId(1);
        dto.setUpdatedBy(1);
        dtos.add(dto);

        CampusEmployee ce = new CampusEmployee();
        ce.setCmpsEmployeeId(100);
        Employee employee = new Employee(); 
        employee.setEmp_id(1);
        employee.setPayRollId("EMP001");
        Campus campus = new Campus(); 
        campus.setCampusId(1);
        ce.setEmpId(employee);
        ce.setCmpsId(campus);

        lenient().when(employeeRepository.findByPayrollId("EMP001")).thenReturn(Optional.of(employee));
        lenient().when(campusEmployeeRepository.findByEmpIdAndCmpsId(1, 1)).thenReturn(List.of(ce));
        lenient().when(campusEmployeeRepository.save(any(CampusEmployee.class))).thenReturn(ce);

        List<CampusEmployeeDTO> result = campusEmployeeService.unassignCampusesFromEmployee(dtos);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(campusEmployeeRepository, times(1)).save(any(CampusEmployee.class));
    }

    @Test
    void testGetEmployeeLocation_WithPrimaryCampus() {
        Employee employee = new Employee();
        employee.setEmp_id(1);
        Campus campus = new Campus();
        campus.setCampusId(1);
        campus.setCampusName("Main Campus");
        
        State state = new State(); state.setStateId(1); state.setStateName("State1");
        City city = new City(); city.setCityId(1); city.setCityName("City1");
        campus.setState(state);
        campus.setCity(city);
        
        employee.setCampus_id(campus);

        lenient().when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        lenient().when(campusEmployeeRepository.findByEmpId(1)).thenReturn(new ArrayList<>());

        EmployeeLocationDTO result = campusEmployeeService.getEmployeeLocation(1);

        assertNotNull(result);
        assertEquals(1, result.getCampusId());
        assertEquals("Main Campus", result.getCampusName());
        assertEquals("State1", result.getStateName());
        assertEquals("City1", result.getCityName());
    }

    @Test
    void testGetEmployeeLocation_WithMultiCampuses() {
        Employee employee = new Employee();
        employee.setEmp_id(1);
        
        lenient().when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));

        CampusEmployee ce = new CampusEmployee();
        Campus campus = new Campus();
        campus.setCampusId(2);
        campus.setCampusName("Extra Campus");
        ce.setCmpsId(campus);

        lenient().when(campusEmployeeRepository.findByEmpId(1)).thenReturn(List.of(ce));

        EmployeeLocationDTO result = campusEmployeeService.getEmployeeLocation(1);

        assertNotNull(result);
        assertEquals(1, result.getCampusDetails().size());
        assertEquals(2, result.getCampusDetails().get(0).getCampusId());
        assertEquals("Extra Campus", result.getCampusDetails().get(0).getCampusName());
    }

    @Test
    void testGetEmployeeLocation_WithSharedEmployees() {
        Employee employee = new Employee();
        employee.setEmp_id(1);
        
        lenient().when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        lenient().when(campusEmployeeRepository.findByEmpId(1)).thenReturn(new ArrayList<>());

        SharedEmployee se = new SharedEmployee();
        Campus campus = new Campus();
        campus.setCampusId(3);
        campus.setCampusName("Shared Campus");
        se.setCmpsId(campus);

        lenient().when(sharedEmployeeRepository.findActiveByEmpId(1)).thenReturn(List.of(se));

        EmployeeLocationDTO result = campusEmployeeService.getEmployeeLocation(1);

        assertNotNull(result);
        assertEquals(1, result.getCampusDetails().size());
        assertEquals(3, result.getCampusDetails().get(0).getCampusId());
    }
    
    @Test
    void testAssignCampusesToEmployee_WithNullCreatedByAndActive() {
        List<CampusEmployeeDTO> dtos = new ArrayList<>();
        CampusEmployeeDTO dto = new CampusEmployeeDTO();
        dto.setPayrollId("EMP001");
        dto.setCmpsId(1);
        dto.setCreatedBy(null);
        dtos.add(dto);

        Employee employee = new Employee(); 
        employee.setEmp_id(1);
        employee.setPayRollId("EMP001");
        Campus campus = new Campus(); 
        campus.setCampusId(1);

        lenient().when(employeeRepository.findByPayrollId("EMP001")).thenReturn(Optional.of(employee));
        lenient().when(campusRepository.findById(1)).thenReturn(Optional.of(campus));
        lenient().when(campusEmployeeRepository.findByEmpIdAndCmpsId(1, 1)).thenReturn(new ArrayList<>());
        
        CampusEmployee savedEntity = new CampusEmployee();
        savedEntity.setEmpId(employee);
        savedEntity.setCmpsId(campus);
        lenient().when(campusEmployeeRepository.save(any(CampusEmployee.class))).thenReturn(savedEntity);

        List<CampusEmployeeDTO> result = campusEmployeeService.assignCampusesToEmployee(dtos);
        assertNotNull(result);
    }

    @Test
    void testUnassignCampusesFromEmployee_OnlyCampusEmployeeFound() {
        List<CampusEmployeeDTO> dtos = new ArrayList<>();
        CampusEmployeeDTO dto = new CampusEmployeeDTO();
        dto.setPayrollId("EMP001");
        dto.setCmpsId(1);
        dtos.add(dto);

        CampusEmployee ce = new CampusEmployee();
        ce.setCmpsEmployeeId(100);
        Employee employee = new Employee(); 
        employee.setEmp_id(1);
        employee.setPayRollId("EMP001");
        Campus campus = new Campus(); 
        campus.setCampusId(1);
        ce.setEmpId(employee);
        ce.setCmpsId(campus);

        lenient().when(employeeRepository.findByPayrollId("EMP001")).thenReturn(Optional.of(employee));
        lenient().when(campusEmployeeRepository.findByEmpIdAndCmpsId(1, 1)).thenReturn(List.of(ce));
        lenient().when(campusEmployeeRepository.save(any(CampusEmployee.class))).thenReturn(ce);

        List<CampusEmployeeDTO> result = campusEmployeeService.unassignCampusesFromEmployee(dtos);
        assertEquals(1, result.size());
    }

    @Test
    void testGetEmployeeLocation_PrimaryCampusNoStateNoCity() {
        Employee employee = new Employee();
        employee.setEmp_id(1);
        Campus campus = new Campus();
        campus.setCampusId(1);
        campus.setCampusName("Main Campus");
        campus.setState(null);
        campus.setCity(null);
        employee.setCampus_id(campus);

        lenient().when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));

        EmployeeLocationDTO result = campusEmployeeService.getEmployeeLocation(1);

        assertNotNull(result);
        assertEquals(1, result.getCampusId());
        assertNull(result.getStateName());
        assertNull(result.getCityName());
    }

    @Test
    void testGetEmployeeLocation_NoPrimaryFound() {
        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setCampus_id(null);

        lenient().when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        lenient().when(campusEmployeeRepository.findByEmpId(1)).thenReturn(new ArrayList<>());
        lenient().when(sharedEmployeeRepository.findActiveByEmpId(1)).thenReturn(new ArrayList<>());

        EmployeeLocationDTO result = campusEmployeeService.getEmployeeLocation(1);
        assertNotNull(result);
        assertNull(result.getCampusId());
    }
}
