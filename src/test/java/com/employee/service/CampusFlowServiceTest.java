package com.employee.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import com.employee.dto.EmployeeDropdownDTO;
import com.employee.dto.EmployeeFullDetailsDTO;
import com.employee.dto.GenericDropdownDTO;
import com.employee.entity.BusinessType;
import com.employee.entity.CampusProfileView;
import com.employee.entity.Department;
import com.employee.entity.Designation;
import com.employee.entity.EmpDetails;
import com.employee.entity.EmpSubject;
import com.employee.entity.Employee;
import com.employee.entity.Gender;
import com.employee.entity.Subject;
import com.employee.repository.BusinessTypeRepository;
import com.employee.repository.CampusProfileViewRepository;
import com.employee.repository.CampusRepository;
import com.employee.repository.DepartmentRepository;
import com.employee.repository.EmpDetailsRepository;
import com.employee.repository.EmpSubjectRepository;
import com.employee.repository.EmployeeRepository;

@ExtendWith(MockitoExtension.class)
public class CampusFlowServiceTest {

    @Mock
    private CampusRepository campusRepository;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private CampusProfileViewRepository campusProfileViewRepository;
    @Mock
    private EmpDetailsRepository empDetailsRepository;
    @Mock
    private EmpSubjectRepository empSubjectRepository;
    @Mock
    private BusinessTypeRepository businessTypeRepository;
    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private CampusFlowService campusFlowService;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAllBusinessTypes() {
        List<BusinessType> businessTypes = new ArrayList<>();
        businessTypes.add(new BusinessType());
        when(businessTypeRepository.findAll()).thenReturn(businessTypes);

        List<BusinessType> result = campusFlowService.getAllBusinessTypes();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetCampusesByCityAndBusinessForDropdown() {
        List<GenericDropdownDTO> dropdowns = new ArrayList<>();
        dropdowns.add(new GenericDropdownDTO(1, "Test Campus"));
        when(campusRepository.findCampusDropdownByCityAndBusinessId(1, 1)).thenReturn(dropdowns);

        List<GenericDropdownDTO> result = campusFlowService.getCampusesByCityAndBusinessForDropdown(1, 1);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Campus", result.get(0).getName());
    }

    @Test
    void testGetActiveEmployeesByDepartmentAndCampusForDropdown() {
        // Employee with Payroll ID (Success)
        Employee emp1 = new Employee();
        emp1.setEmp_id(1);
        emp1.setFirst_name("John");
        emp1.setLast_name("Doe");
        emp1.setPayRollId("PAY123");
        
        Designation designation = new Designation();
        designation.setDesignation_id(1);
        designation.setDesignation_name("Developer");
        emp1.setDesignation(designation);

        // Employee with NULL Payroll ID (Should be filtered out - covers line 67)
        Employee emp2 = new Employee();
        emp2.setPayRollId(null);

        // Employee with EMPTY Payroll ID (Should be filtered out - covers line 67)
        Employee emp3 = new Employee();
        emp3.setPayRollId("");

        when(employeeRepository.findActiveEmployeesByDepartmentAndCampus(1, 1))
            .thenReturn(List.of(emp1, emp2, emp3));

        List<EmployeeDropdownDTO> result = campusFlowService.getActiveEmployeesByDepartmentAndCampusForDropdown(1, 1);

        assertNotNull(result);
        assertEquals(1, result.size()); // Only emp1 should pass filter
        assertEquals("John Doe", result.get(0).getEmpName());
    }


    @Test
    void testGetCampusDetailsByCmpsId() {
        // Covers line 93 (Previously Red)
        CampusProfileView view = new CampusProfileView();
        when(campusProfileViewRepository.findCampusDetailsByCmpsId(1)).thenReturn(List.of(view));

        List<CampusProfileView> result = campusFlowService.getCampusDetailsByCmpsId(1);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetEmployeeFullDetailsByCampusId_NoEmployees() {
        // Covers lines 100, 101 (Previously Red/Yellow)
        when(employeeRepository.findActiveEmployeesByCampusId(1)).thenReturn(new ArrayList<>());

        List<EmployeeFullDetailsDTO> result = campusFlowService.getEmployeeFullDetailsByCampusId(1);

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    void testGetEmployeeFullDetailsByCampusId() {
        // Employee 1: Full data (Success)
        Employee emp1 = new Employee();
        emp1.setEmp_id(1);
        emp1.setFirst_name("John");
        emp1.setLast_name("Doe");
        emp1.setPayRollId("PAY123");
        Designation des1 = new Designation(); des1.setDesignation_name("Dev"); emp1.setDesignation(des1);
        Gender gen1 = new Gender(); gen1.setGenderName("M"); emp1.setGender(gen1);

        // Employee 2: No Payroll ID (Filtered - covers line 124 yellow)
        Employee emp2 = new Employee();
        emp2.setEmp_id(2);
        emp2.setPayRollId(null);

        // Employee 3: No Details (Covers line 137 yellow/false)
        Employee emp3 = new Employee();
        emp3.setEmp_id(3);
        emp3.setPayRollId("PAY999");
        emp3.setDesignation(des1);
        emp3.setGender(gen1);

        when(employeeRepository.findActiveEmployeesByCampusId(1)).thenReturn(List.of(emp1, emp2, emp3));

        // EmpDetails for Duplicate Key test (Covers line 112 red)
        EmpDetails det1 = new EmpDetails(); det1.setEmployee_id(emp1); det1.setDate_of_birth(Date.valueOf("1990-01-01"));
        EmpDetails det1Duplicate = new EmpDetails(); det1Duplicate.setEmployee_id(emp1); 

        when(empDetailsRepository.findByEmployee_idIn(anyList())).thenReturn(List.of(det1, det1Duplicate));

        // Subjects
        EmpSubject es1 = new EmpSubject(); es1.setEmp_id(emp1); 
        Subject s1 = new Subject(); s1.setSubject_name("Java"); es1.setSubject_id(s1);
        when(empSubjectRepository.findByEmp_idInWithSubjectName(anyList())).thenReturn(List.of(es1));

        List<EmployeeFullDetailsDTO> result = campusFlowService.getEmployeeFullDetailsByCampusId(1);

        assertNotNull(result);
        assertEquals(2, result.size()); // emp1 and emp3 (emp3 has PAY999)
        assertEquals("John Doe", result.get(0).getEmpName());
        assertEquals(36, result.get(0).getAge()); // 2026 - 1990
    }

    @Test
    void testGetActiveDepartments() {
        Department department = new Department();
        department.setDepartment_id(1);
        department.setDepartment_name("IT");
        
        when(departmentRepository.findByIsActive(1)).thenReturn(List.of(department));

        List<GenericDropdownDTO> result = campusFlowService.getActiveDepartments();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("IT", result.get(0).getName());
    }
}
