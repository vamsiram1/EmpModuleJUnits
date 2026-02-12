package com.employee.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Date;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;

import com.employee.dto.CentralOfficeChecklistDTO;
import com.employee.dto.RejectEmployeeByRoleDTO;
import com.employee.dto.IncompletedStatusDTO;
import com.employee.dto.RejectBackToDODTO;
import com.employee.entity.Campus;
import com.employee.entity.City;
import com.employee.entity.Employee;
import com.employee.entity.EmployeeCheckListStatus;
import com.employee.entity.Organization;
import com.employee.exception.ResourceNotFoundException;
import com.employee.repository.CampusRepository;
import com.employee.repository.CityRepository;
import com.employee.repository.EmpAppCheckListDetlRepository;
import com.employee.repository.EmpSalaryInfoRepository;
import com.employee.repository.EmployeeCheckListStatusRepository;
import com.employee.repository.EmployeeRepository;
import com.employee.repository.OrganizationRepository;

@ExtendWith(MockitoExtension.class)
public class CentralOfficeLevelServiceTest {

    @InjectMocks
    private CentralOfficeLevelService centralOfficeLevelService;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmpAppCheckListDetlRepository empAppCheckListDetlRepository;

    @Mock
    private EmployeeCheckListStatusRepository employeeCheckListStatusRepository;

    @Mock
    private CampusRepository campusRepository;

    @Mock
    private CityRepository cityRepository;

    @Mock
    private OrganizationRepository organizationRepository;

    @Mock
    private EmpSalaryInfoRepository empSalaryInfoRepository;

    @Mock
    private PlatformTransactionManager transactionManager;

    @BeforeEach
    void setUp() {
        // Lenient stubbing for transaction manager to avoid unnecessary stubbing errors in tests that don't reach transaction logic
        lenient().when(transactionManager.getTransaction(any())).thenReturn(mock(TransactionStatus.class));
    }

    // --- Tests for updateChecklist ---

    @Test
    void testUpdateChecklist_MissingTempPayrollId() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId(null);
        dto.setCheckListIds("1,2");

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            centralOfficeLevelService.updateChecklist(dto);
        });
        assertEquals("tempPayrollId is required. Please provide a valid temp_payroll_id.", exception.getMessage());
    }

    @Test
    void testUpdateChecklist_MissingCheckListIds() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("");

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            centralOfficeLevelService.updateChecklist(dto);
        });
        assertEquals("checkListIds is required. Please provide checklist IDs (comma-separated string).", exception.getMessage());
    }

    @Test
    void testUpdateChecklist_EmployeeNotFound() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            centralOfficeLevelService.updateChecklist(dto);
        });
        assertEquals("Employee not found with temp_payroll_id: TP123", exception.getMessage());
    }

    @Test
    void testUpdateChecklist_InvalidChecklistId() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("999"); // Assuming 999 is invalid

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setEmp_app_status_id(4);
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(999, 1)).thenReturn(false);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            centralOfficeLevelService.updateChecklist(dto);
        });
        assert(exception.getMessage().contains("Checklist ID 999 not found"));
    }

    @Test
    void testUpdateChecklist_Success_NoPermanentIdGeneration() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1,2");
        dto.setNoticePeriod(null); // No notice period, so no permanent ID generation

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setEmp_app_status_id(4);
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        CentralOfficeChecklistDTO result = centralOfficeLevelService.updateChecklist(dto);

        assertNotNull(result);
        verify(employeeRepository).save(employee);
        assertEquals(confirmStatus, employee.getEmp_check_list_status_id());
        assertEquals("1,2", employee.getEmp_app_check_list_detl_id());
    }

    @Test
    void testUpdateChecklist_Success_GeneratePermanentId() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30 Days");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        
        Campus campus = new Campus();
        City city = new City();
        city.setCityId(10);
        city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);

        Organization org = new Organization();
        org.setPayrollCode(500L);
        org.setPayrollMaxNo(100L);
        employee.setOrg_id(org);

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(10)).thenReturn(Optional.of(city));
        when(employeeRepository.findMaxPayrollIdByKey("HYD500%")).thenReturn("HYD5000000105"); // Max existing
        when(empSalaryInfoRepository.countActiveByEmpId(1)).thenReturn(1L);
        when(empSalaryInfoRepository.updatePayrollIdOnly(anyInt(), anyString())).thenReturn(1);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        centralOfficeLevelService.updateChecklist(dto);

        // Verification
        // Expected ID: Prefix (HYD500) + Next Number (Max(100, 105) + 1 = 106) => HYD500106
        assertEquals("HYD500106", employee.getPayRollId());
        assertEquals("Joh01012023", employee.getPassword());
        verify(empSalaryInfoRepository).updatePayrollIdOnly(1, "HYD500106");
    }

    @Test
    void testUpdateChecklist_GeneratePermanentId_AlreadyExists() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setPayRollId("EXISTING_ID"); // Already has ID

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        
        centralOfficeLevelService.updateChecklist(dto);

        // Should NOT generate new ID
        assertEquals("EXISTING_ID", employee.getPayRollId());
        verify(cityRepository, never()).findById(anyInt()); // Should skip generation logic
    }
    
    @Test
    void testUpdateChecklist_GeneratePermanentId_MissingCampus() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setCampus_id(null); // Missing Campus

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.updateChecklist(dto));
        assert(ex.getMessage().contains("Campus ID (campus_id) is missing"));
    }

    // --- Tests for rejectBackToDO ---

    @Test
    void testRejectBackToDO_MissingTempPayrollId() {
        RejectBackToDODTO dto = new RejectBackToDODTO();
        dto.setTempPayrollId(null);
        
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            centralOfficeLevelService.rejectBackToDO(dto);
        });
        assertEquals("tempPayrollId is required. Please provide a valid temp_payroll_id.", exception.getMessage());
    }

    @Test
    void testRejectBackToDO_MissingRemarks() {
        RejectBackToDODTO dto = new RejectBackToDODTO();
        dto.setTempPayrollId("TP123");
        dto.setRemarks(null);
        
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            centralOfficeLevelService.rejectBackToDO(dto);
        });
        assertEquals("remarks is required. Please provide a reason for rejecting and sending back to DO.", exception.getMessage());
    }

    @Test
    void testRejectBackToDO_CheckRemarksLength() {
        RejectBackToDODTO dto = new RejectBackToDODTO();
        dto.setTempPayrollId("TP123");
        // Create a string > 250 chars
        String longRemarks = "a".repeat(251);
        dto.setRemarks(longRemarks);
        
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            centralOfficeLevelService.rejectBackToDO(dto);
        });
        assert(exception.getMessage().contains("remarks cannot exceed 250 characters"));
    }

    @Test
    void testRejectBackToDO_WrongStatus() {
        RejectBackToDODTO dto = new RejectBackToDODTO();
        dto.setTempPayrollId("TP123");
        dto.setRemarks("Invalid docs");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Approved"); // Not "Pending at CO"
        employee.setEmp_check_list_status_id(status);

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        
        // Mock validateTempPayrollId call (it calls findByTempPayrollId too usually, but logic in service calls it again)
        // Since validateTempPayrollId is private and calls the same repo method, the mock works for both calls if they happen.
        
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            centralOfficeLevelService.rejectBackToDO(dto);
        });
        assert(exception.getMessage().contains("This method only works when employee status is 'Pending at CO'"));
    }

    @Test
    void testRejectBackToDO_Success() {
        RejectBackToDODTO dto = new RejectBackToDODTO();
        dto.setTempPayrollId("TP123");
        dto.setRemarks("Missing signatures");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        
        EmployeeCheckListStatus pendingStatus = new EmployeeCheckListStatus();
        pendingStatus.setCheck_app_status_name("Pending at CO");
        employee.setEmp_check_list_status_id(pendingStatus);

        EmployeeCheckListStatus backStatus = new EmployeeCheckListStatus();
        backStatus.setCheck_app_status_name("Back to DO");
        backStatus.setEmp_app_status_id(5);

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Back to DO")).thenReturn(Optional.of(backStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        RejectBackToDODTO result = centralOfficeLevelService.rejectBackToDO(dto);

        verify(employeeRepository).save(employee);
        assertEquals(backStatus, employee.getEmp_check_list_status_id());
        assertEquals("Missing signatures", employee.getRemarks());
        assertEquals("TP123", result.getTempPayrollId());
    }
    @Test
    void testValidateCheckListIds_NumberFormatException() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1,abc");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        
        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(1, 1)).thenReturn(true);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            centralOfficeLevelService.updateChecklist(dto);
        });
        assertEquals("Invalid checklist ID format: 'abc'. Provided IDs: 1,abc", exception.getMessage());
    }

    @Test
    void testValidateCheckListIds_EmptyParts() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1,,2"); // Empty part in middle
        dto.setNoticePeriod(null);

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        
        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Should succeed and verify 1 and 2 were checked, skipping empty
        assertDoesNotThrow(() -> centralOfficeLevelService.updateChecklist(dto));
        verify(empAppCheckListDetlRepository).existsByIdAndIsActive(1, 1);
        verify(empAppCheckListDetlRepository).existsByIdAndIsActive(2, 1);
    }

    @Test
    void testGeneratePermanentId_MissingOrganization() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setCampus_id(new Campus()); // Present
        employee.setOrg_id(null); // Missing

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.updateChecklist(dto));
        assert(ex.getMessage().contains("Organization missing for employee"));
    }

    @Test
    void testGeneratePermanentId_MissingFirstName() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("Jo"); // Too short
        
        Campus campus = new Campus();
        City city = new City();
        city.setCityId(1);
        city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);
        
        Organization org = new Organization();
        org.setPayrollCode(500L);
        org.setPayrollMaxNo(100L);
        employee.setOrg_id(org);

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(anyInt())).thenReturn(Optional.of(city));
        when(empSalaryInfoRepository.countActiveByEmpId(1)).thenReturn(1L);
        when(empSalaryInfoRepository.updatePayrollIdOnly(anyInt(), anyString())).thenReturn(1);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> centralOfficeLevelService.updateChecklist(dto));
        assertEquals("Cannot generate password. Employee first name is missing or < 3 letters.", ex.getMessage());
    }

    @Test
    void testGeneratePermanentId_MissingDOJ() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(null); // Missing
        
        Campus campus = new Campus();
        City city = new City();
        city.setCityId(1);
        city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);
        
        Organization org = new Organization();
        org.setPayrollCode(500L);
        org.setPayrollMaxNo(100L);
        employee.setOrg_id(org);

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(anyInt())).thenReturn(Optional.of(city));
        when(empSalaryInfoRepository.countActiveByEmpId(1)).thenReturn(1L);
        when(empSalaryInfoRepository.updatePayrollIdOnly(anyInt(), anyString())).thenReturn(1);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> centralOfficeLevelService.updateChecklist(dto));
        assertEquals("Cannot generate password. Employee date of join is missing.", ex.getMessage());
    }

    @Test
    void testUpdateEmpSalaryInfo_RetryLogic_TriggerConflict() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        
        Campus campus = new Campus();
        City city = new City();
        city.setCityId(10);
        city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);

        Organization org = new Organization();
        org.setPayrollCode(500L);
        org.setPayrollMaxNo(100L);
        employee.setOrg_id(org);

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(10)).thenReturn(Optional.of(city));
        when(employeeRepository.findMaxPayrollIdByKey("HYD500%")).thenReturn("HYD5000000105"); 
        when(empSalaryInfoRepository.countActiveByEmpId(1)).thenReturn(1L); // Active record exists

        // Mock failure on first call, success on second
        when(empSalaryInfoRepository.updatePayrollIdOnly(anyInt(), anyString()))
            .thenThrow(new RuntimeException("invalid byte sequence")) // 1st attempt
            .thenReturn(1); // 2nd attempt (retry)

        assertDoesNotThrow(() -> centralOfficeLevelService.updateChecklist(dto));
        
        // Verify optimization was called
        verify(empSalaryInfoRepository).optimizeTriggerScope();
        // Verify update called twice (once failed, once value)
        verify(empSalaryInfoRepository, times(2)).updatePayrollIdOnly(anyInt(), anyString());
    }

    @Test
    void testUpdateEmpSalaryInfo_FatalError() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        
        Campus campus = new Campus();
        City city = new City();
        city.setCityId(10);
        campus.setCity(city);
        employee.setCampus_id(campus);

        Organization org = new Organization();
        org.setPayrollCode(500L);
        employee.setOrg_id(org);

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(10)).thenReturn(Optional.of(city));
        when(empSalaryInfoRepository.countActiveByEmpId(1)).thenReturn(1L);
        
        // Mock fatal error
        when(empSalaryInfoRepository.updatePayrollIdOnly(anyInt(), anyString()))
            .thenThrow(new RuntimeException("permission denied")); // Fatal

        // Should not throw, but log error and finish
        assertDoesNotThrow(() -> centralOfficeLevelService.updateChecklist(dto));
        
        // Verify it TRIED optimization then retried and failed? 
        // Logic: if "invalid byte sequence", it retries. If "permission denied", it is NOT that, so it logs "ABORTED" and finishes.
        // Wait, line 382: } else { System.out.println("ABORTED"); }
        // So "permission denied" goes to ABORTED block directly unless it contains "invalid byte sequence". 
        // Correct.
        verify(empSalaryInfoRepository, times(1)).updatePayrollIdOnly(anyInt(), anyString());
        verify(empSalaryInfoRepository, never()).optimizeTriggerScope();
    }
    
    @Test
    void testUpdateEmpSalaryInfo_ZeroRows() {
         CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        
        Campus campus = new Campus();
        City city = new City();
        city.setCityId(10);
        campus.setCity(city);
        employee.setCampus_id(campus);

        Organization org = new Organization();
        org.setPayrollCode(500L);
        employee.setOrg_id(org);

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(10)).thenReturn(Optional.of(city));
        when(empSalaryInfoRepository.countActiveByEmpId(1)).thenReturn(1L);
        
        // Mock 0 updated rows
        when(empSalaryInfoRepository.updatePayrollIdOnly(anyInt(), anyString())).thenReturn(0);

        // Logic throws "Zero rows updated", cached by catch(Exception), logs ABORTED.
        assertDoesNotThrow(() -> centralOfficeLevelService.updateChecklist(dto));
    }
    @Test
    void testGeneratePermanentId_NullMasterBase() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        
        Campus campus = new Campus();
        City city = new City();
        city.setCityId(10);
        city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);

        Organization org = new Organization();
        org.setPayrollCode(500L);
        org.setPayrollMaxNo(null); // NULL Master Base
        employee.setOrg_id(org);

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(10)).thenReturn(Optional.of(city));
        when(employeeRepository.findMaxPayrollIdByKey("HYD500%")).thenReturn(null); // No existing
        when(empSalaryInfoRepository.countActiveByEmpId(1)).thenReturn(1L);
        when(empSalaryInfoRepository.updatePayrollIdOnly(anyInt(), anyString())).thenReturn(1);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        centralOfficeLevelService.updateChecklist(dto);

        // Expected: Max(0, 0) + 1 = 1 => HYD5001
        assertEquals("HYD5001", employee.getPayRollId());
    }

    @Test
    void testGeneratePermanentId_ParsingError() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        
        Campus campus = new Campus();
        City city = new City();
        city.setCityId(10);
        city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);

        Organization org = new Organization();
        org.setPayrollCode(500L);
        org.setPayrollMaxNo(100L);
        employee.setOrg_id(org);

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(10)).thenReturn(Optional.of(city));
        
        // Malformed ID that causes parsing error
        when(employeeRepository.findMaxPayrollIdByKey("HYD500%")).thenReturn("HYD500INVALID"); 
        
        when(empSalaryInfoRepository.countActiveByEmpId(1)).thenReturn(1L);
        when(empSalaryInfoRepository.updatePayrollIdOnly(anyInt(), anyString())).thenReturn(1);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        centralOfficeLevelService.updateChecklist(dto);

        // Code catches exp, sets currentEmpMax=0. Next = Max(100, 0) + 1 = 101 => HYD500101
        assertEquals("HYD500101", employee.getPayRollId());
    }

    @Test
    void testUpdateEmpSalaryInfo_NoActiveRecords() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        
        Campus campus = new Campus();
        City city = new City();
        city.setCityId(10);
        city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);

        Organization org = new Organization();
        org.setPayrollCode(500L);
        org.setPayrollMaxNo(100L);
        employee.setOrg_id(org);

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(10)).thenReturn(Optional.of(city));
        when(employeeRepository.findMaxPayrollIdByKey("HYD500%")).thenReturn(null);
        
        // NO active records
        when(empSalaryInfoRepository.countActiveByEmpId(1)).thenReturn(0L);
        when(empSalaryInfoRepository.countActiveByTempId("TP123")).thenReturn(0L);

        centralOfficeLevelService.updateChecklist(dto);

        // Verification: Verify UPDATE was NEVER called
        verify(empSalaryInfoRepository, never()).updatePayrollIdOnly(anyInt(), anyString());
        verify(empSalaryInfoRepository, never()).updatePayrollIdByTempId(anyString(), anyString());
    }

    @Test
    void testUpdateEmpSalaryInfo_TempIdOnly() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        
        Campus campus = new Campus();
        City city = new City();
        city.setCityId(10);
        city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);

        Organization org = new Organization();
        org.setPayrollCode(500L);
        org.setPayrollMaxNo(100L);
        employee.setOrg_id(org);

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(10)).thenReturn(Optional.of(city));
        
        // Setup: No active by ID, but active by TempID
        when(empSalaryInfoRepository.countActiveByEmpId(1)).thenReturn(0L);
        when(empSalaryInfoRepository.countActiveByTempId("TP123")).thenReturn(1L);
        when(empSalaryInfoRepository.updatePayrollIdByTempId(anyString(), anyString())).thenReturn(1);

        centralOfficeLevelService.updateChecklist(dto);

        // Verification: Verify updatePayrollIdByTempId WAS called
        verify(empSalaryInfoRepository).updatePayrollIdByTempId("TP123", "HYD500101");
        verify(empSalaryInfoRepository, never()).updatePayrollIdOnly(anyInt(), anyString());
    }

    @Test
    void testRejectBackToDO_ExistingRemarks() {
        RejectBackToDODTO dto = new RejectBackToDODTO();
        dto.setTempPayrollId("TP123");
        dto.setRemarks("New Reason");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setRemarks("Old Reason"); // Existing
        
        EmployeeCheckListStatus pendingStatus = new EmployeeCheckListStatus();
        pendingStatus.setCheck_app_status_name("Pending at CO");
        employee.setEmp_check_list_status_id(pendingStatus);

        EmployeeCheckListStatus backStatus = new EmployeeCheckListStatus();
        backStatus.setCheck_app_status_name("Back to DO");
        backStatus.setEmp_app_status_id(5);

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Back to DO")).thenReturn(Optional.of(backStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        centralOfficeLevelService.rejectBackToDO(dto);

        // Should replace
        assertEquals("New Reason", employee.getRemarks());
    }

    @Test
    void testUpdateChecklist_NullEmployeeStatus() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setEmp_check_list_status_id(null); // Null Status

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Should proceed without error even if old status is null
        assertDoesNotThrow(() -> centralOfficeLevelService.updateChecklist(dto));
        assertEquals(confirmStatus, employee.getEmp_check_list_status_id());
    }

    @Test
    void testUpdateChecklist_ConfirmStatusMissing() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");

        Employee employee = new Employee();
        employee.setTempPayrollId("TP123");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.empty()); // Missing

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.updateChecklist(dto));
        assert(ex.getMessage().contains("EmployeeCheckListStatus with name 'Confirm' not found"));
    }

    @Test
    void testUpdateChecklist_EmptyNoticePeriod() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod(""); // Empty string

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setPayRollId(null); // No ID

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        centralOfficeLevelService.updateChecklist(dto);

        // Verification: Verify ID Generation skipped (no City lookup)
        verify(cityRepository, never()).findById(anyInt());
        assertEquals(null, employee.getPayRollId());
    }

    @Test
    void testGeneratePermanentId_CityNotFound() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        
        Campus campus = new Campus();
        campus.setCity(new City()); // City obj exists but repo lookup will fail
        employee.setCampus_id(campus);
        employee.setOrg_id(new Organization());

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        
        // Mock City Lookup FAILURE
        when(cityRepository.findById(anyInt())).thenReturn(Optional.empty()); 

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.updateChecklist(dto));
        assert(ex.getMessage().contains("City not found for city_id"));
    }

    @Test
    void testUpdateEmpSalaryInfo_Retry_TempIDPath() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        
        Campus campus = new Campus();
        City city = new City();
        city.setCityId(10);
        city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);

        Organization org = new Organization();
        org.setPayrollCode(500L);
        org.setPayrollMaxNo(100L);
        employee.setOrg_id(org);

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(10)).thenReturn(Optional.of(city));
        
        when(empSalaryInfoRepository.countActiveByEmpId(1)).thenReturn(0L); // No ID records
        when(empSalaryInfoRepository.countActiveByTempId("TP123")).thenReturn(1L); // Temp records exist

        // Mock failure on first call (using TempID update), success on retry
        when(empSalaryInfoRepository.updatePayrollIdByTempId(anyString(), anyString()))
            .thenThrow(new RuntimeException("tfn_encrypt_sal failure")) // 1st attempt
            .thenReturn(1); // 2nd attempt

        centralOfficeLevelService.updateChecklist(dto);
        
        // Verify Retry happened on TempID path
        verify(empSalaryInfoRepository, times(2)).updatePayrollIdByTempId(anyString(), anyString());
    }

    @Test
    void testUpdateEmpSalaryInfo_Retry_FatalPermissionDenied() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        
        Campus campus = new Campus();
        City city = new City();
        city.setCityId(10);
        campus.setCity(city);
        employee.setCampus_id(campus);
        Organization org = new Organization();
        org.setPayrollCode(500L);
        org.setPayrollMaxNo(100L);
        employee.setOrg_id(org);

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(anyInt())).thenReturn(Optional.of(city));
        when(empSalaryInfoRepository.countActiveByEmpId(1)).thenReturn(1L);

        // Fail 1st attempt with trigger error
        // Fail optimization with fatal error
        when(empSalaryInfoRepository.updatePayrollIdOnly(anyInt(), anyString()))
             .thenThrow(new RuntimeException("invalid byte sequence"));
             
        doAnswer(invocation -> { throw new RuntimeException("permission denied"); })
             .when(empSalaryInfoRepository).optimizeTriggerScope();

        // Should catch fatal, log it, and NOT proceed to 2nd update attempt
        centralOfficeLevelService.updateChecklist(dto);
        
        verify(empSalaryInfoRepository, times(1)).updatePayrollIdOnly(anyInt(), anyString()); // Only 1 attempt
    }

    @Test
    void testRejectBackToDO_BackStatusMissing() {
        RejectBackToDODTO dto = new RejectBackToDODTO();
        dto.setTempPayrollId("TP123");
        dto.setRemarks("Reason");

        Employee employee = new Employee();
        employee.setTempPayrollId("TP123");
        
        EmployeeCheckListStatus pendingStatus = new EmployeeCheckListStatus();
        pendingStatus.setCheck_app_status_name("Pending at CO");
        employee.setEmp_check_list_status_id(pendingStatus);

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Back to DO")).thenReturn(Optional.empty()); // Missing

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.rejectBackToDO(dto));
        assert(ex.getMessage().contains("EmployeeCheckListStatus with name 'Back to DO' not found"));
    }

    @Test
    void testRejectBackToDO_RaceCondition() {
        RejectBackToDODTO dto = new RejectBackToDODTO();
        dto.setTempPayrollId("TP123");
        dto.setRemarks("Reason");
        
        // Mock to return employee on first call (validation), then empty on second call
        when(employeeRepository.findByTempPayrollId("TP123"))
            .thenReturn(Optional.of(new Employee()))
            .thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.rejectBackToDO(dto));
        assert(ex.getMessage().contains("Employee not found with temp_payroll_id"));
    }

    @Test
    void testRejectBackToDO_EmployeeStatusNull() {
        RejectBackToDODTO dto = new RejectBackToDODTO();
        dto.setTempPayrollId("TP123");
        dto.setRemarks("Reason");

        Employee employee = new Employee();
        employee.setTempPayrollId("TP123");
        employee.setEmp_id(1);
        employee.setEmp_check_list_status_id(null);

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.rejectBackToDO(dto));
        assert(ex.getMessage().contains("does not have a status set"));
    }

    // --- NEW TESTS FOR IMPROVED BRANCH COVERAGE ---

    @Test
    void testValidateTempPayrollId_NullInput() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId(null); // Null instead of empty
        dto.setCheckListIds("1");

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            centralOfficeLevelService.updateChecklist(dto);
        });
        assertEquals("tempPayrollId is required. Please provide a valid temp_payroll_id.", exception.getMessage());
    }

    @Test
    void testUpdateEmpSalaryInfo_NullTempId() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId(null); // NULL temp ID
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        
        Campus campus = new Campus();
        City city = new City();
        city.setCityId(10);
        city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);

        Organization org = new Organization();
        org.setPayrollCode(500L);
        org.setPayrollMaxNo(100L);
        employee.setOrg_id(org);

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(10)).thenReturn(Optional.of(city));
        when(employeeRepository.findMaxPayrollIdByKey("HYD500%")).thenReturn("HYD5000000105");
        
        // No active records by emp_id
        when(empSalaryInfoRepository.countActiveByEmpId(1)).thenReturn(0L);
        // Since tempId is null, countActiveByTempId won't be called
        when(empSalaryInfoRepository.countAllByEmpId(1)).thenReturn(0L);
        
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Should complete without calling salary update since no records exist
        assertDoesNotThrow(() -> centralOfficeLevelService.updateChecklist(dto));
        
        // Verify salary update was NOT called
        verify(empSalaryInfoRepository, never()).updatePayrollIdOnly(anyInt(), anyString());
        verify(empSalaryInfoRepository, never()).updatePayrollIdByTempId(anyString(), anyString());
    }

    @Test
    void testRejectBackToDO_NullExistingRemarks() {
        RejectBackToDODTO dto = new RejectBackToDODTO();
        dto.setTempPayrollId("TP123");
        dto.setRemarks("New remarks");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setRemarks(null); // NULL existing remarks
        
        EmployeeCheckListStatus pendingStatus = new EmployeeCheckListStatus();
        pendingStatus.setCheck_app_status_name("Pending at CO");
        employee.setEmp_check_list_status_id(pendingStatus);

        EmployeeCheckListStatus backStatus = new EmployeeCheckListStatus();
        backStatus.setCheck_app_status_name("Back to DO");
        backStatus.setEmp_app_status_id(5);

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Back to DO")).thenReturn(Optional.of(backStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        centralOfficeLevelService.rejectBackToDO(dto);

        // Should set new remarks (not update existing)
        assertEquals("New remarks", employee.getRemarks());
    }

    @Test
    void testRejectBackToDO_EmptyExistingRemarks() {
        RejectBackToDODTO dto = new RejectBackToDODTO();
        dto.setTempPayrollId("TP123");
        dto.setRemarks("New remarks");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setRemarks("   "); // Empty/whitespace existing remarks
        
        EmployeeCheckListStatus pendingStatus = new EmployeeCheckListStatus();
        pendingStatus.setCheck_app_status_name("Pending at CO");
        employee.setEmp_check_list_status_id(pendingStatus);

        EmployeeCheckListStatus backStatus = new EmployeeCheckListStatus();
        backStatus.setCheck_app_status_name("Back to DO");
        backStatus.setEmp_app_status_id(5);

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Back to DO")).thenReturn(Optional.of(backStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        centralOfficeLevelService.rejectBackToDO(dto);

        // Should set new remarks (not update existing since it's empty)
        assertEquals("New remarks", employee.getRemarks());
    }

    @Test
    void testUpdateChecklist_EmptyPayrollIdString() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setPayRollId("   "); // Empty string (not null)
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        
        Campus campus = new Campus();
        City city = new City();
        city.setCityId(10);
        city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);

        Organization org = new Organization();
        org.setPayrollCode(500L);
        org.setPayrollMaxNo(100L);
        employee.setOrg_id(org);

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(10)).thenReturn(Optional.of(city));
        when(employeeRepository.findMaxPayrollIdByKey("HYD500%")).thenReturn(null);
        when(empSalaryInfoRepository.countActiveByEmpId(1)).thenReturn(1L);
        when(empSalaryInfoRepository.updatePayrollIdOnly(anyInt(), anyString())).thenReturn(1);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        centralOfficeLevelService.updateChecklist(dto);

        // Should generate new ID since empty string is treated as missing
        assertEquals("HYD500101", employee.getPayRollId());
    }

    @Test
    void testUpdateEmpSalaryInfo_PermissionDeniedInRetry() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        
        Campus campus = new Campus();
        City city = new City();
        city.setCityId(10);
        city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);

        Organization org = new Organization();
        org.setPayrollCode(500L);
        org.setPayrollMaxNo(100L);
        employee.setOrg_id(org);

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(10)).thenReturn(Optional.of(city));
        when(employeeRepository.findMaxPayrollIdByKey("HYD500%")).thenReturn("HYD5000000105");
        when(empSalaryInfoRepository.countActiveByEmpId(1)).thenReturn(1L);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // First attempt fails with trigger error
        when(empSalaryInfoRepository.updatePayrollIdOnly(anyInt(), anyString()))
            .thenThrow(new RuntimeException("invalid byte sequence for encoding"));

        // Optimization throws permission denied
        doAnswer(invocation -> { 
            throw new RuntimeException("permission denied for relation emp_salary_info"); 
        }).when(empSalaryInfoRepository).optimizeTriggerScope();

        // Should not throw, just log and continue
        assertDoesNotThrow(() -> centralOfficeLevelService.updateChecklist(dto));
        
        verify(empSalaryInfoRepository, times(1)).updatePayrollIdOnly(anyInt(), anyString());
        verify(empSalaryInfoRepository, times(1)).optimizeTriggerScope();
    }

    @Test
    void testUpdateEmpSalaryInfo_NonTriggerError() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        
        Campus campus = new Campus();
        City city = new City();
        city.setCityId(10);
        city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);

        Organization org = new Organization();
        org.setPayrollCode(500L);
        org.setPayrollMaxNo(100L);
        employee.setOrg_id(org);

        EmployeeCheckListStatus confirmStatus = new EmployeeCheckListStatus();
        confirmStatus.setCheck_app_status_name("Confirm");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(confirmStatus));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(10)).thenReturn(Optional.of(city));
        when(employeeRepository.findMaxPayrollIdByKey("HYD500%")).thenReturn("HYD5000000105");
        when(empSalaryInfoRepository.countActiveByEmpId(1)).thenReturn(1L);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Fail with a non-trigger error (should go to ABORTED path)
        when(empSalaryInfoRepository.updatePayrollIdOnly(anyInt(), anyString()))
            .thenThrow(new RuntimeException("connection timeout"));

        // Should not throw, just log ABORTED and continue
        assertDoesNotThrow(() -> centralOfficeLevelService.updateChecklist(dto));
        
        // Verify optimization was NOT called (not a trigger error)
        verify(empSalaryInfoRepository, never()).optimizeTriggerScope();
    }

    @Test
    void testMarkAsIncompleted_Success() {
        com.employee.dto.IncompletedStatusDTO dto = new com.employee.dto.IncompletedStatusDTO();
        dto.setTempPayrollId("TP123");
        dto.setRemarks("Missing info");

        Employee employee = new Employee();
        employee.setTempPayrollId("TP123");
        
        EmployeeCheckListStatus rejectedStatus = new EmployeeCheckListStatus();
        rejectedStatus.setCheck_app_status_name("Rejected by DO");
        employee.setEmp_check_list_status_id(rejectedStatus);

        EmployeeCheckListStatus incompletedStatus = new EmployeeCheckListStatus();
        incompletedStatus.setCheck_app_status_name("Incompleted");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Incompleted")).thenReturn(Optional.of(incompletedStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        centralOfficeLevelService.markAsIncompleted(dto);

        assertEquals(incompletedStatus, employee.getEmp_check_list_status_id());
        assertEquals("Missing info", employee.getRemarks());
    }

    @Test
    void testMarkAsIncompleted_WrongStatus() {
        com.employee.dto.IncompletedStatusDTO dto = new com.employee.dto.IncompletedStatusDTO();
        dto.setTempPayrollId("TP123");
        dto.setRemarks("Missing info");

        Employee employee = new Employee();
        employee.setTempPayrollId("TP123");
        
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Confirm"); // Not Rejected

        employee.setEmp_check_list_status_id(status);

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.markAsIncompleted(dto));
        assert(ex.getMessage().contains("Cannot mark as Incompleted. Current status is 'Confirm'"));
    }

    @Test
    void testRejectEmployeeByRole_DO() {
        com.employee.dto.RejectEmployeeByRoleDTO dto = new com.employee.dto.RejectEmployeeByRoleDTO();
        dto.setTempPayrollId("TP123");
        dto.setRemarks("DO rejection");
        dto.setRole("DO");

        Employee employee = new Employee();
        employee.setTempPayrollId("TP123");
        
        EmployeeCheckListStatus pendingStatus = new EmployeeCheckListStatus();
        pendingStatus.setCheck_app_status_name("Pending at DO");
        employee.setEmp_check_list_status_id(pendingStatus);

        EmployeeCheckListStatus rejectedStatus = new EmployeeCheckListStatus();
        rejectedStatus.setCheck_app_status_name("Rejected by DO");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Rejected by DO")).thenReturn(Optional.of(rejectedStatus));

        centralOfficeLevelService.rejectEmployeeByRole(dto);

        assertEquals(rejectedStatus, employee.getEmp_check_list_status_id());
    }

    @Test
    void testRejectEmployeeByRole_CO() {
        com.employee.dto.RejectEmployeeByRoleDTO dto = new com.employee.dto.RejectEmployeeByRoleDTO();
        dto.setTempPayrollId("TP123");
        dto.setRemarks("CO rejection");
        dto.setRole("CO");

        Employee employee = new Employee();
        employee.setTempPayrollId("TP123");
        
        EmployeeCheckListStatus pendingStatus = new EmployeeCheckListStatus();
        pendingStatus.setCheck_app_status_name("Pending at CO");
        employee.setEmp_check_list_status_id(pendingStatus);

        EmployeeCheckListStatus rejectedStatus = new EmployeeCheckListStatus();
        rejectedStatus.setCheck_app_status_name("Rejected by CO");

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Rejected by CO")).thenReturn(Optional.of(rejectedStatus));

        centralOfficeLevelService.rejectEmployeeByRole(dto);

        assertEquals(rejectedStatus, employee.getEmp_check_list_status_id());
    }

    @Test
    void testRejectEmployeeByRole_InvalidRole() {
        com.employee.dto.RejectEmployeeByRoleDTO dto = new com.employee.dto.RejectEmployeeByRoleDTO();
        dto.setTempPayrollId("TP123");
        dto.setRole("INVALID");

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.rejectEmployeeByRole(dto));
        assert(ex.getMessage().contains("Invalid role: 'INVALID'"));
    }

    @Test
    void testValidateCheckListIds_EmptyIdInMiddle() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1,,3"); // Empty in middle

        Employee employee = new Employee();
        employee.setTempPayrollId("TP123");
        
        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(1, 1)).thenReturn(true);
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(3, 1)).thenReturn(true);

        assertDoesNotThrow(() -> centralOfficeLevelService.updateChecklist(dto));
    }

    @Test
    void testValidateCheckListIds_InvalidFormat() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1,abc,3");

        Employee employee = new Employee();
        employee.setTempPayrollId("TP123");
        
        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(1, 1)).thenReturn(true);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.updateChecklist(dto));
        assertTrue(ex.getMessage().contains("Invalid checklist ID format"));
    }

    @Test
    void testGeneratePermanentId_CampusMissing() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setCampus_id(null); // MISSING

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.updateChecklist(dto));
        assertTrue(ex.getMessage().contains("The Campus ID (campus_id) is missing"));
    }

    @Test
    void testGeneratePermanentId_OrgMissing() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setCampus_id(new Campus());
        employee.setOrg_id(null); // MISSING

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.updateChecklist(dto));
        assertTrue(ex.getMessage().contains("Organization missing"));
    }

    @Test
    void testGeneratePermanentId_InvalidMaxIdFormat() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        Campus campus = new Campus();
        City city = new City(); city.setCityId(1); city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);
        Organization org = new Organization(); org.setPayrollCode(500L); org.setPayrollMaxNo(100L);
        employee.setOrg_id(org);

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(1)).thenReturn(Optional.of(city));
        
        // Mock maxExistingId that starts with prefix but has invalid number part
        when(employeeRepository.findMaxPayrollIdByKey("HYD500%")).thenReturn("HYD500INVALID");

        // Should log warning and use masterBase
        assertDoesNotThrow(() -> centralOfficeLevelService.updateChecklist(dto));
        assertEquals("HYD500101", employee.getPayRollId());
    }

    @Test
    void testUpdateChecklist_ShortFirstName() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("Jo"); // TOO SHORT
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        
        Campus campus = new Campus();
        City city = new City(); city.setCityId(1); city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);
        Organization org = new Organization(); org.setPayrollCode(500L); org.setPayrollMaxNo(100L);
        employee.setOrg_id(org);

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(1)).thenReturn(Optional.of(city));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> centralOfficeLevelService.updateChecklist(dto));
        assertTrue(ex.getMessage().contains("first name is missing or < 3 letters"));
    }

    @Test
    void testUpdateChecklist_DateOfJoinMissing() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(null); // MISSING
        
        Campus campus = new Campus();
        City city = new City(); city.setCityId(1); city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);
        Organization org = new Organization(); org.setPayrollCode(500L); org.setPayrollMaxNo(100L);
        employee.setOrg_id(org);

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(1)).thenReturn(Optional.of(city));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> centralOfficeLevelService.updateChecklist(dto));
        assertTrue(ex.getMessage().contains("date of join is missing"));
    }

    @Test
    void testMarkAsIncompleted_EmptyParams() {
        IncompletedStatusDTO dto = new IncompletedStatusDTO();
        dto.setTempPayrollId(" ");
        dto.setRemarks("valid");
        assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.markAsIncompleted(dto));

        dto.setTempPayrollId("TP123");
        dto.setRemarks(" ");
        assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.markAsIncompleted(dto));
    }

    @Test
    void testMarkAsIncompleted_IncompletedStatusNotFound() {
        IncompletedStatusDTO dto = new IncompletedStatusDTO();
        dto.setTempPayrollId("TP123");
        dto.setRemarks("remarks");

        Employee employee = new Employee();
        EmployeeCheckListStatus rejStatus = new EmployeeCheckListStatus();
        rejStatus.setCheck_app_status_name("Rejected by DO");
        employee.setEmp_check_list_status_id(rejStatus);

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Incompleted")).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.markAsIncompleted(dto));
        assertTrue(ex.getMessage().contains("'Incompleted' not found"));
    }

    @Test
    void testUpdateEmpSalaryInfo_NullMessageMatch() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        Campus campus = new Campus();
        City city = new City(); city.setCityId(1); city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);
        Organization org = new Organization(); org.setPayrollCode(500L); org.setPayrollMaxNo(100L);
        employee.setOrg_id(org);

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(1)).thenReturn(Optional.of(city));
        when(empSalaryInfoRepository.countActiveByEmpId(1)).thenReturn(1L);

        // Throw exception with NULL message
        when(empSalaryInfoRepository.updatePayrollIdOnly(anyInt(), anyString())).thenThrow(new RuntimeException((String)null));

        assertDoesNotThrow(() -> centralOfficeLevelService.updateChecklist(dto));
        verify(empSalaryInfoRepository, never()).optimizeTriggerScope();
    }

    @Test
    void testUpdateEmpSalaryInfo_FatalNullMessage() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        Campus campus = new Campus();
        City city = new City(); city.setCityId(1); city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);
        Organization org = new Organization(); org.setPayrollCode(500L); org.setPayrollMaxNo(100L);
        employee.setOrg_id(org);

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(1)).thenReturn(Optional.of(city));
        when(empSalaryInfoRepository.countActiveByEmpId(1)).thenReturn(1L);

        // 1st attempt fails with trigger error
        when(empSalaryInfoRepository.updatePayrollIdOnly(anyInt(), anyString())).thenThrow(new RuntimeException("tfn_encrypt_sal"));
        // Fatal fix fails with NULL message
        doAnswer(i -> { throw new RuntimeException((String)null); }).when(empSalaryInfoRepository).optimizeTriggerScope();

        assertDoesNotThrow(() -> centralOfficeLevelService.updateChecklist(dto));
    }

    @Test
    void testGeneratePermanentId_MasterBaseNull() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        Campus campus = new Campus();
        City city = new City(); city.setCityId(1); city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);
        Organization org = new Organization(); org.setPayrollCode(500L); 
        org.setPayrollMaxNo(null); // NULL BASE
        employee.setOrg_id(org);

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        when(cityRepository.findById(1)).thenReturn(Optional.of(city));
        when(employeeRepository.findMaxPayrollIdByKey("HYD500%")).thenReturn(null);

        centralOfficeLevelService.updateChecklist(dto);
        assertEquals("HYD5001", employee.getPayRollId()); // Base 0 + 1
    }

    @Test
    void testUpdateChecklist_PrevPermanentIdNotNull() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setTempPayrollId("TP123");
        employee.setPayRollId("EXISTING"); // NOT NULL

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(1, 1)).thenReturn(true);

        centralOfficeLevelService.updateChecklist(dto);
        assertEquals("EXISTING", employee.getPayRollId());
        verify(cityRepository, never()).findById(anyInt());
    }

    @Test
    void testRejectEmployeeByRole_EmptyParams() {
        RejectEmployeeByRoleDTO dto = new RejectEmployeeByRoleDTO();
        dto.setRole("DO");
        dto.setTempPayrollId(" ");
        dto.setRemarks("remarks");
        assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.rejectEmployeeByRole(dto));

        dto.setTempPayrollId("TP123");
        dto.setRemarks(" ");
        assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.rejectEmployeeByRole(dto));
    }

    @Test
    void testRejectEmployeeByRole_StatusNotFound() {
        RejectEmployeeByRoleDTO dto = new RejectEmployeeByRoleDTO();
        dto.setRole("DO");
        dto.setTempPayrollId("TP123");
        dto.setRemarks("remarks");

        Employee employee = new Employee();
        EmployeeCheckListStatus pendingStatus = new EmployeeCheckListStatus();
        pendingStatus.setCheck_app_status_name("Pending at DO");
        employee.setEmp_check_list_status_id(pendingStatus); // Must be 'Pending at DO' to pass initial check

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        // Mock status 5 (Rejected by DO) not found
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Rejected by DO")).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.rejectEmployeeByRole(dto));
        assertTrue(ex.getMessage().contains("'Rejected by DO' not found"));
    }

    @Test
    void testRejectEmployeeByRole_StatusNotFound_CO() {
        RejectEmployeeByRoleDTO dto = new RejectEmployeeByRoleDTO();
        dto.setRole("CO");
        dto.setTempPayrollId("TP123");
        dto.setRemarks("remarks");

        Employee employee = new Employee();
        EmployeeCheckListStatus pendingStatus = new EmployeeCheckListStatus();
        pendingStatus.setCheck_app_status_name("Pending at CO");
        employee.setEmp_check_list_status_id(pendingStatus); // Must be 'Pending at CO' to pass initial check

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        // Mock status 11 (Rejected by CO) not found
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Rejected by CO")).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.rejectEmployeeByRole(dto));
        assertTrue(ex.getMessage().contains("'Rejected by CO' not found"));
    }

    @Test
    void testRejectBackToDO_StatusMissing() {
        RejectBackToDODTO dto = new RejectBackToDODTO();
        dto.setTempPayrollId("TP123");
        dto.setRemarks("remarks");

        Employee employee = new Employee();
        employee.setEmp_check_list_status_id(null); // NULL STATUS

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.rejectBackToDO(dto));
        assertTrue(ex.getMessage().contains("only works when employee status is 'Pending at CO'"));
    }

    @Test
    void testRejectBackToDO_WrongStatusName() {
        RejectBackToDODTO dto = new RejectBackToDODTO();
        dto.setTempPayrollId("TP123");
        dto.setRemarks("remarks");

        Employee employee = new Employee();
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Draft"); // WRONG NAME
        employee.setEmp_check_list_status_id(status);

        when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.rejectBackToDO(dto));
        assertTrue(ex.getMessage().contains("only works when employee status is 'Pending at CO'"));
    }

    @Test
    void testRejectByDO_NullStatus() {
        com.employee.dto.RejectEmployeeDTO dto = new com.employee.dto.RejectEmployeeDTO("TP123", "Reason");
        Employee employee = new Employee();
        employee.setTempPayrollId("TP123");
        employee.setEmp_check_list_status_id(null); // NULL STATUS

        lenient().when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.rejectByDO(dto));
        assertTrue(ex.getMessage().contains("Current status is 'null'"));
    }

    @Test
    void testRejectByCO_NullStatus() {
        com.employee.dto.RejectEmployeeDTO dto = new com.employee.dto.RejectEmployeeDTO("TP123", "Reason");
        Employee employee = new Employee();
        employee.setTempPayrollId("TP123");
        employee.setEmp_check_list_status_id(null); // NULL STATUS

        lenient().when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.rejectByCO(dto));
        assertTrue(ex.getMessage().contains("Current status is 'null'"));
    }

    @Test
    void testMarkAsIncompleted_NullStatus() {
        IncompletedStatusDTO dto = new IncompletedStatusDTO();
        dto.setTempPayrollId("TP123");
        dto.setRemarks("Reason");
        Employee employee = new Employee();
        employee.setTempPayrollId("TP123");
        employee.setEmp_check_list_status_id(null); // NULL STATUS

        lenient().when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.markAsIncompleted(dto));
        assertTrue(ex.getMessage().contains("Current status is 'null'"));
    }

    @Test
    void testRejectEmployeeByRole_NullRole() {
        RejectEmployeeByRoleDTO dto = new RejectEmployeeByRoleDTO();
        dto.setRole(null);
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> centralOfficeLevelService.rejectEmployeeByRole(dto));
        assertEquals("Role is required. Valid values are 'DO' or 'CO'.", ex.getMessage());
    }

    @Test
    void testUpdateEmpSalaryInfo_FatalExceptionNullMessage() {
        CentralOfficeChecklistDTO dto = new CentralOfficeChecklistDTO();
        dto.setTempPayrollId("TP123");
        dto.setCheckListIds("1");
        dto.setNoticePeriod("30");

        Employee employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TP123");
        employee.setFirst_name("John");
        employee.setDate_of_join(Date.valueOf("2023-01-01"));
        Campus campus = new Campus();
        City city = new City(); city.setCityId(1); city.setPayroll_city_code("HYD");
        campus.setCity(city);
        employee.setCampus_id(campus);
        Organization org = new Organization(); org.setPayrollCode(500L); org.setPayrollMaxNo(100L);
        employee.setOrg_id(org);

        lenient().when(employeeRepository.findByTempPayrollId("TP123")).thenReturn(Optional.of(employee));
        lenient().when(employeeCheckListStatusRepository.findByCheck_app_status_name("Confirm")).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        lenient().when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        lenient().when(cityRepository.findById(1)).thenReturn(Optional.of(city));
        lenient().when(empSalaryInfoRepository.countActiveByEmpId(1)).thenReturn(1L);

        // 1. First attempt fails with trigger error to enter retry block
        // 2. Second attempt fails with NULL message exception in fatal block
        lenient().when(empSalaryInfoRepository.updatePayrollIdOnly(anyInt(), anyString()))
            .thenThrow(new RuntimeException("invalid byte sequence"))
            .thenThrow(new RuntimeException((String)null));

        assertDoesNotThrow(() -> centralOfficeLevelService.updateChecklist(dto));
    }
}
