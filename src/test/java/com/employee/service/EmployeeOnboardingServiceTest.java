package com.employee.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.employee.dto.BasicInfoDTO;
import com.employee.dto.EmployeeOnboardingDTO;
import com.employee.dto.TempPayrollIdResponseDTO;
import com.employee.entity.Campus;
import com.employee.entity.EmpDetails;
import com.employee.entity.EmpPfDetails;
import com.employee.entity.Employee;
import com.employee.entity.EmployeeCheckListStatus;
import com.employee.entity.SkillTestDetails;
import com.employee.exception.ResourceNotFoundException;
import com.employee.repository.EmpDetailsRepository;
import com.employee.repository.EmpPfDetailsRepository;
import com.employee.repository.EmployeeCheckListStatusRepository;
import com.employee.repository.EmployeeRepository;
import com.employee.repository.SkillTestDetailsRepository;

@ExtendWith(MockitoExtension.class)
class EmployeeOnboardingServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmpDetailsRepository empDetailsRepository;

    @Mock
    private EmpPfDetailsRepository empPfDetailsRepository;

    @Mock
    private SkillTestDetailsRepository skillTestDetailsRepository;

    @Mock
    private EmployeeCheckListStatusRepository employeeCheckListStatusRepository;

    @Mock
    private EmployeeValidationService employeeValidationService;

    @Mock
    private EmployeeEntityPreparationService entityPreparationService;

    @InjectMocks
    private EmployeeOnboardingService onboardingService;

    private BasicInfoDTO basicInfo;
    private Employee hrEmployee;
    private Campus campus;

    @BeforeEach
    void setUp() {
        basicInfo = new BasicInfoDTO();
        basicInfo.setTempPayrollId("");
        basicInfo.setAdhaarNo(123456789012L);
        basicInfo.setPrimaryMobileNo(9876543210L);

        campus = new Campus();
        campus.setCampusId(1);
        campus.setIsActive(1);
        campus.setCode(101);

        hrEmployee = new Employee();
        hrEmployee.setEmp_id(100);
        hrEmployee.setCampus_id(campus);
    }

    @Test
    void testGenerateOrValidateTempPayrollId_NullBasicInfo() {
        assertThrows(ResourceNotFoundException.class, () -> onboardingService.generateOrValidateTempPayrollId(100, null));
    }

    @Test
    void testGenerateOrValidateTempPayrollId_ValidationFailure() {
        doThrow(new RuntimeException("Validation failed")).when(employeeValidationService).validateOnboardingData(any());
        assertThrows(RuntimeException.class, () -> onboardingService.generateOrValidateTempPayrollId(100, basicInfo));
    }

    @Test
    void testGenerateOrValidateTempPayrollId_HrEmployeeNotFound() {
        when(employeeRepository.findById(100)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> onboardingService.generateOrValidateTempPayrollId(100, basicInfo));
    }

    @Test
    void testGenerateOrValidateTempPayrollId_HrEmployeeCampusIssues() {
        // No campus
        hrEmployee.setCampus_id(null);
        when(employeeRepository.findById(100)).thenReturn(Optional.of(hrEmployee));
        assertThrows(ResourceNotFoundException.class, () -> onboardingService.generateOrValidateTempPayrollId(100, basicInfo));

        // Inactive campus
        hrEmployee.setCampus_id(campus);
        campus.setIsActive(0);
        assertThrows(ResourceNotFoundException.class, () -> onboardingService.generateOrValidateTempPayrollId(100, basicInfo));

        // Campus isActive is null
        campus.setIsActive(null);
        assertThrows(ResourceNotFoundException.class, () -> onboardingService.generateOrValidateTempPayrollId(100, basicInfo));

        // Campus code 0
        campus.setIsActive(1);
        campus.setCode(0);
        assertThrows(ResourceNotFoundException.class, () -> onboardingService.generateOrValidateTempPayrollId(100, basicInfo));
    }

    @Test
    void testGenerateOrValidateTempPayrollId_AadhaarPhoneRequirements() {
        when(employeeRepository.findById(100)).thenReturn(Optional.of(hrEmployee));
        
        // Aadhaar missing
        basicInfo.setAdhaarNo(null);
        assertThrows(ResourceNotFoundException.class, () -> onboardingService.generateOrValidateTempPayrollId(100, basicInfo));
        
        // Phone missing
        basicInfo.setAdhaarNo(123456789012L);
        basicInfo.setPrimaryMobileNo(null);
        assertThrows(ResourceNotFoundException.class, () -> onboardingService.generateOrValidateTempPayrollId(100, basicInfo));
    }

    @Test
    void testGenerateOrValidateTempPayrollId_TempIdProvided_SkillTestOnly() {
        when(employeeRepository.findById(100)).thenReturn(Optional.of(hrEmployee));
        basicInfo.setTempPayrollId("TEMP1010001");
        
        when(skillTestDetailsRepository.findActiveByTempPayrollId("TEMP1010001")).thenReturn(Optional.of(new SkillTestDetails()));
        when(employeeRepository.findByTempPayrollId("TEMP1010001")).thenReturn(Optional.empty());
        
        // Orchestration mocks
        Employee newEmp = new Employee();
        newEmp.setEmp_id(200);
        when(entityPreparationService.prepareEmployeeEntity(any())).thenReturn(newEmp);
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Incompleted")).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        when(entityPreparationService.prepareEmpDetailsEntity(any(), any(), any(), any())).thenReturn(new EmpDetails());
        when(entityPreparationService.prepareEmpPfDetailsEntity(any(), any(), any())).thenReturn(new EmpPfDetails());
        when(employeeRepository.save(any())).thenReturn(newEmp);
        
        TempPayrollIdResponseDTO result = onboardingService.generateOrValidateTempPayrollId(100, basicInfo);
        assertEquals("TEMP1010001", result.getTempPayrollId());
        assertEquals(200, result.getEmployeeId());
    }

    @Test
    void testGenerateOrValidateTempPayrollId_DuplicatePhoneInSkillTest() {
        when(employeeRepository.findById(100)).thenReturn(Optional.of(hrEmployee));
        basicInfo.setTempPayrollId(null);
        
        when(skillTestDetailsRepository.findActiveByAadhaarNo(anyLong())).thenReturn(Optional.empty());
        when(empDetailsRepository.findByAdhaar_no(anyLong())).thenReturn(Optional.empty());
        
        SkillTestDetails std = new SkillTestDetails();
        std.setTempPayrollId("TEMPPR1");
        when(skillTestDetailsRepository.findActiveByContactNumber(9876543210L)).thenReturn(Optional.of(std));
        
        assertThrows(ResourceNotFoundException.class, () -> onboardingService.generateOrValidateTempPayrollId(100, basicInfo));
    }

    @Test
    void testGenerateOrValidateTempPayrollId_InactiveEmployeeReOnboarding() {
        when(employeeRepository.findById(100)).thenReturn(Optional.of(hrEmployee));
        basicInfo.setTempPayrollId(null);
        
        when(skillTestDetailsRepository.findActiveByAadhaarNo(anyLong())).thenReturn(Optional.empty());
        
        Employee inactiveEmp = new Employee();
        inactiveEmp.setEmp_id(400);
        inactiveEmp.setIs_active(0);
        EmpDetails ed = new EmpDetails();
        ed.setEmployee_id(inactiveEmp);
        when(empDetailsRepository.findByAdhaar_no(123456789012L)).thenReturn(Optional.of(ed));
        
        when(skillTestDetailsRepository.findActiveByContactNumber(anyLong())).thenReturn(Optional.empty());
        when(employeeRepository.findByPrimary_mobile_no(anyLong())).thenReturn(Optional.empty());
        
        // Mock ID generation
        when(skillTestDetailsRepository.findMaxTempPayrollIdByKey(anyString())).thenReturn("TEMP1010005");
        when(employeeRepository.findMaxTempPayrollIdByKey(anyString())).thenReturn("TEMP1010002");
        
        // Orchestration
        Employee newEmp = new Employee();
        newEmp.setEmp_id(500);
        when(entityPreparationService.prepareEmployeeEntity(any())).thenReturn(newEmp);
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Incompleted")).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        when(entityPreparationService.prepareEmpDetailsEntity(any(), any(), any(), any())).thenReturn(new EmpDetails());
        when(entityPreparationService.prepareEmpPfDetailsEntity(any(), any(), any())).thenReturn(new EmpPfDetails());
        when(employeeRepository.save(any())).thenReturn(newEmp);
        
        TempPayrollIdResponseDTO result = onboardingService.generateOrValidateTempPayrollId(100, basicInfo);
        assertEquals("TEMP1010006", result.getTempPayrollId());
    }

    @Test
    void testGenerateOrValidateTempPayrollId_FullUpdate_EmailCollision() {
        when(employeeRepository.findById(100)).thenReturn(Optional.of(hrEmployee));
        basicInfo.setTempPayrollId("TEMP1010001");
        
        Employee existingEmp = new Employee();
        existingEmp.setEmp_id(600);
        when(skillTestDetailsRepository.findActiveByTempPayrollId(anyString())).thenReturn(Optional.of(new SkillTestDetails()));
        when(employeeRepository.findByTempPayrollId(anyString())).thenReturn(Optional.of(existingEmp));
        
        when(entityPreparationService.prepareEmpDetailsEntity(any(), any(), any(), any())).thenReturn(new EmpDetails());
        when(entityPreparationService.prepareEmpPfDetailsEntity(any(), any(), any())).thenReturn(new EmpPfDetails());
        when(employeeRepository.save(any())).thenReturn(existingEmp);

        // Case: EmpDetails not in DB, but email belongs to ANOTHER active employee
        when(empDetailsRepository.findByEmployeeId(600)).thenReturn(Optional.empty());
        
        EmpDetails detailsWithCollidingEmail = new EmpDetails();
        detailsWithCollidingEmail.setPersonal_email("collision@test.com");
        Employee anotherActiveEmp = new Employee();
        anotherActiveEmp.setEmp_id(700);
        anotherActiveEmp.setIs_active(1);
        detailsWithCollidingEmail.setEmployee_id(anotherActiveEmp);
        
        basicInfo.setEmail("collision@test.com");
        // We need to mock the preparation service to return an EmpDetails with this email
        EmpDetails preparedDetails = new EmpDetails();
        preparedDetails.setPersonal_email("collision@test.com");
        when(entityPreparationService.prepareEmpDetailsEntity(any(), any(), any(), any())).thenReturn(preparedDetails);
        
        when(empDetailsRepository.findByPersonal_email("collision@test.com")).thenReturn(Optional.of(detailsWithCollidingEmail));
        
        assertThrows(ResourceNotFoundException.class, () -> onboardingService.generateOrValidateTempPayrollId(100, basicInfo));
    }

    @Test
    void testGenerateOrValidateTempPayrollId_FullSuccess_Insert() {
        when(employeeRepository.findById(100)).thenReturn(Optional.of(hrEmployee));
        basicInfo.setTempPayrollId(null); // Trigger Insert Mode
        
        when(skillTestDetailsRepository.findActiveByAadhaarNo(anyLong())).thenReturn(Optional.empty());
        when(empDetailsRepository.findByAdhaar_no(anyLong())).thenReturn(Optional.empty());
        when(skillTestDetailsRepository.findActiveByContactNumber(anyLong())).thenReturn(Optional.empty());
        when(employeeRepository.findByPrimary_mobile_no(anyLong())).thenReturn(Optional.empty());
        
        when(skillTestDetailsRepository.findMaxTempPayrollIdByKey(anyString())).thenReturn(null);
        when(employeeRepository.findMaxTempPayrollIdByKey(anyString())).thenReturn(null);
        
        Employee newEmp = new Employee();
        newEmp.setEmp_id(800);
        when(entityPreparationService.prepareEmployeeEntity(any())).thenReturn(newEmp);
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Incompleted")).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        
        EmpDetails preparedDetails = new EmpDetails();
        preparedDetails.setPersonal_email("new@test.com");
        when(entityPreparationService.prepareEmpDetailsEntity(any(), any(), any(), any())).thenReturn(preparedDetails);
        when(entityPreparationService.prepareEmpPfDetailsEntity(any(), any(), any())).thenReturn(new EmpPfDetails());
        
        when(employeeRepository.save(any())).thenReturn(newEmp);
        when(empDetailsRepository.findByPersonal_email(anyString())).thenReturn(Optional.empty());

        TempPayrollIdResponseDTO result = onboardingService.generateOrValidateTempPayrollId(100, basicInfo);
        
        assertEquals("TEMP1010001", result.getTempPayrollId());
        verify(empDetailsRepository).save(any());
        verify(empPfDetailsRepository).save(any());
    }

    @Test
    void testGenerateOrValidateTempPayrollId_BothFound() {
        when(employeeRepository.findById(100)).thenReturn(Optional.of(hrEmployee));
        basicInfo.setTempPayrollId("TEMP1010001");
        
        Employee existingEmp = new Employee();
        existingEmp.setEmp_id(900);
        when(skillTestDetailsRepository.findActiveByTempPayrollId(anyString())).thenReturn(Optional.of(new SkillTestDetails()));
        when(employeeRepository.findByTempPayrollId(anyString())).thenReturn(Optional.of(existingEmp));
        
        when(entityPreparationService.prepareEmpDetailsEntity(any(), any(), any(), any())).thenReturn(new EmpDetails());
        when(entityPreparationService.prepareEmpPfDetailsEntity(any(), any(), any())).thenReturn(new EmpPfDetails());
        when(employeeRepository.save(any())).thenReturn(existingEmp);

        TempPayrollIdResponseDTO result = onboardingService.generateOrValidateTempPayrollId(100, basicInfo);
        assertEquals(900, result.getEmployeeId());
    }

    @Test
    void testGenerateOrValidateTempPayrollId_EmployeeOnlyFound() {
        when(employeeRepository.findById(100)).thenReturn(Optional.of(hrEmployee));
        basicInfo.setTempPayrollId("TEMP1010001");
        
        Employee existingEmp = new Employee();
        existingEmp.setEmp_id(1000);
        when(skillTestDetailsRepository.findActiveByTempPayrollId(anyString())).thenReturn(Optional.empty());
        when(employeeRepository.findByTempPayrollId(anyString())).thenReturn(Optional.of(existingEmp));
        
        when(entityPreparationService.prepareEmpDetailsEntity(any(), any(), any(), any())).thenReturn(new EmpDetails());
        when(entityPreparationService.prepareEmpPfDetailsEntity(any(), any(), any())).thenReturn(new EmpPfDetails());
        when(employeeRepository.save(any())).thenReturn(existingEmp);

        TempPayrollIdResponseDTO result = onboardingService.generateOrValidateTempPayrollId(100, basicInfo);
        assertEquals(1000, result.getEmployeeId());
    }

    @Test
    void testGenerateOrValidateTempPayrollId_MalformedMaxIds() {
        when(employeeRepository.findById(100)).thenReturn(Optional.of(hrEmployee));
        basicInfo.setTempPayrollId(null);
        
        lenient().when(skillTestDetailsRepository.findActiveByAadhaarNo(anyLong())).thenReturn(Optional.empty());
        lenient().when(empDetailsRepository.findByAdhaar_no(anyLong())).thenReturn(Optional.empty());
        lenient().when(skillTestDetailsRepository.findActiveByContactNumber(anyLong())).thenReturn(Optional.empty());
        lenient().when(employeeRepository.findByPrimary_mobile_no(anyLong())).thenReturn(Optional.empty());
        
        // Malformed IDs
        when(skillTestDetailsRepository.findMaxTempPayrollIdByKey(anyString())).thenReturn("TEMP101MALFORMED");
        when(employeeRepository.findMaxTempPayrollIdByKey(anyString())).thenReturn("TEMP101XXXX");
        
        Employee newEmp = new Employee();
        when(entityPreparationService.prepareEmployeeEntity(any())).thenReturn(newEmp);
        when(employeeCheckListStatusRepository.findByCheck_app_status_name(any())).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        when(entityPreparationService.prepareEmpDetailsEntity(any(), any(), any(), any())).thenReturn(new EmpDetails());
        when(entityPreparationService.prepareEmpPfDetailsEntity(any(), any(), any())).thenReturn(new EmpPfDetails());
        when(employeeRepository.save(any())).thenReturn(newEmp);

        TempPayrollIdResponseDTO result = onboardingService.generateOrValidateTempPayrollId(100, basicInfo);
        assertEquals("TEMP1010001", result.getTempPayrollId()); // maxValue remains 0
    }

    @Test
    void testGenerateOrValidateTempPayrollId_UpdateWithExistingEntities() {
        when(employeeRepository.findById(100)).thenReturn(Optional.of(hrEmployee));
        basicInfo.setTempPayrollId("TEMP1010001");
        
        Employee existingEmp = new Employee();
        existingEmp.setEmp_id(1100);
        when(skillTestDetailsRepository.findActiveByTempPayrollId(anyString())).thenReturn(Optional.of(new SkillTestDetails()));
        when(employeeRepository.findByTempPayrollId(anyString())).thenReturn(Optional.of(existingEmp));
        
        when(employeeRepository.save(any())).thenReturn(existingEmp);
        
        EmpDetails existingDetails = new EmpDetails();
        when(empDetailsRepository.findByEmployeeId(1100)).thenReturn(Optional.of(existingDetails));
        
        EmpPfDetails existingPF = new EmpPfDetails();
        when(empPfDetailsRepository.findByEmployeeId(1100)).thenReturn(Optional.of(existingPF));

        when(entityPreparationService.prepareEmpDetailsEntity(any(), any(), any(), any())).thenReturn(new EmpDetails());
        when(entityPreparationService.prepareEmpPfDetailsEntity(any(), any(), any())).thenReturn(new EmpPfDetails());

        onboardingService.generateOrValidateTempPayrollId(100, basicInfo);
        
        verify(empDetailsRepository).save(existingDetails);
        verify(empPfDetailsRepository).save(existingPF);
    }

    @Test
    void testGenerateOrValidateTempPayrollId_NullPfDetails() {
        when(employeeRepository.findById(100)).thenReturn(Optional.of(hrEmployee));
        basicInfo.setTempPayrollId("TEMP1010001");
        
        Employee existingEmp = new Employee();
        existingEmp.setEmp_id(1200);
        when(skillTestDetailsRepository.findActiveByTempPayrollId(anyString())).thenReturn(Optional.of(new SkillTestDetails()));
        when(employeeRepository.findByTempPayrollId(anyString())).thenReturn(Optional.of(existingEmp));
        
        when(entityPreparationService.prepareEmpDetailsEntity(any(), any(), any(), any())).thenReturn(new EmpDetails());
        // Return null for PF details
        when(entityPreparationService.prepareEmpPfDetailsEntity(any(), any(), any())).thenReturn(null);
        when(employeeRepository.save(any())).thenReturn(existingEmp);

        onboardingService.generateOrValidateTempPayrollId(100, basicInfo);
        verify(empPfDetailsRepository, never()).save(any());
    }

    @Test
    void testGenerateOrValidateTempPayrollId_ZeroAadhaarPhone() {
        when(employeeRepository.findById(100)).thenReturn(Optional.of(hrEmployee));
        
        // Aadhaar <= 0
        basicInfo.setTempPayrollId(null);
        basicInfo.setAdhaarNo(0L);
        assertThrows(ResourceNotFoundException.class, () -> onboardingService.generateOrValidateTempPayrollId(100, basicInfo));
        
        // Phone <= 0
        basicInfo.setAdhaarNo(123456789012L);
        basicInfo.setPrimaryMobileNo(0L);
        assertThrows(ResourceNotFoundException.class, () -> onboardingService.generateOrValidateTempPayrollId(100, basicInfo));
    }

    @Test
    void testGenerateOrValidateTempPayrollId_Insert_NoEmail() {
        when(employeeRepository.findById(100)).thenReturn(Optional.of(hrEmployee));
        basicInfo.setTempPayrollId(null);
        basicInfo.setEmail(null);
        
        lenient().when(skillTestDetailsRepository.findMaxTempPayrollIdByKey(anyString())).thenReturn(null);
        lenient().when(employeeRepository.findMaxTempPayrollIdByKey(anyString())).thenReturn(null);

        Employee newEmp = new Employee();
        newEmp.setEmp_id(1400);
        when(entityPreparationService.prepareEmployeeEntity(any())).thenReturn(newEmp);
        when(employeeCheckListStatusRepository.findByCheck_app_status_name(any())).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        
        EmpDetails preparedDetails = new EmpDetails();
        preparedDetails.setPersonal_email(null);
        when(entityPreparationService.prepareEmpDetailsEntity(any(), any(), any(), any())).thenReturn(preparedDetails);
        when(employeeRepository.save(any())).thenReturn(newEmp);

        onboardingService.generateOrValidateTempPayrollId(100, basicInfo);
        verify(empDetailsRepository).save(preparedDetails);
    }

    @Test
    void testGenerateOrValidateTempPayrollId_Update_DetailsNotFoundNoEmail() {
        when(employeeRepository.findById(100)).thenReturn(Optional.of(hrEmployee));
        basicInfo.setTempPayrollId("TEMP1010001");
        
        Employee existingEmp = new Employee();
        existingEmp.setEmp_id(1500);
        when(employeeRepository.findByTempPayrollId(anyString())).thenReturn(Optional.of(existingEmp));
        when(employeeRepository.save(any())).thenReturn(existingEmp);

        when(empDetailsRepository.findByEmployeeId(1500)).thenReturn(Optional.empty());
        
        EmpDetails preparedDetails = new EmpDetails();
        preparedDetails.setPersonal_email(""); // Empty email
        when(entityPreparationService.prepareEmpDetailsEntity(any(), any(), any(), any())).thenReturn(preparedDetails);

        onboardingService.generateOrValidateTempPayrollId(100, basicInfo);
        verify(empDetailsRepository).save(preparedDetails);
    }
    @Test
    void testGenerateOrValidateTempPayrollId_Update_PfDetailsNotFound() {
        when(employeeRepository.findById(100)).thenReturn(Optional.of(hrEmployee));
        basicInfo.setTempPayrollId("TEMP1010001");
        
        Employee existingEmp = new Employee();
        existingEmp.setEmp_id(1600);
        when(employeeRepository.findByTempPayrollId(anyString())).thenReturn(Optional.of(existingEmp));
        when(employeeRepository.save(any())).thenReturn(existingEmp);

        when(empDetailsRepository.findByEmployeeId(1600)).thenReturn(Optional.of(new EmpDetails()));
        
        // PF details NOT found in DB
        when(empPfDetailsRepository.findByEmployeeId(1600)).thenReturn(Optional.empty());
        
        EmpPfDetails preparedPF = new EmpPfDetails();
        when(entityPreparationService.prepareEmpPfDetailsEntity(any(), any(), any())).thenReturn(preparedPF);

        onboardingService.generateOrValidateTempPayrollId(100, basicInfo);
        verify(empPfDetailsRepository).save(preparedPF);
    }

    @Test
    void testGenerateOrValidateTempPayrollId_Insert_ExistingEmailInactive() {
        when(employeeRepository.findById(100)).thenReturn(Optional.of(hrEmployee));
        basicInfo.setTempPayrollId(null);
        basicInfo.setEmail("inactive@test.com");
        
        lenient().when(skillTestDetailsRepository.findMaxTempPayrollIdByKey(anyString())).thenReturn(null);
        lenient().when(employeeRepository.findMaxTempPayrollIdByKey(anyString())).thenReturn(null);

        Employee newEmp = new Employee();
        newEmp.setEmp_id(1300);
        when(entityPreparationService.prepareEmployeeEntity(any())).thenReturn(newEmp);
        when(employeeCheckListStatusRepository.findByCheck_app_status_name(any())).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        
        EmpDetails preparedDetails = new EmpDetails();
        preparedDetails.setPersonal_email("inactive@test.com");
        when(entityPreparationService.prepareEmpDetailsEntity(any(), any(), any(), any())).thenReturn(preparedDetails);
        when(employeeRepository.save(any())).thenReturn(newEmp);

        // Email exists but employee is INACTIVE
        Employee inactiveEmp = new Employee();
        inactiveEmp.setEmp_id(1301);
        inactiveEmp.setIs_active(0);
        EmpDetails existingDetails = new EmpDetails();
        existingDetails.setEmployee_id(inactiveEmp);
        
        when(empDetailsRepository.findByPersonal_email("inactive@test.com")).thenReturn(Optional.of(existingDetails));

        onboardingService.generateOrValidateTempPayrollId(100, basicInfo);
        verify(empDetailsRepository).save(existingDetails);
    }

    @Test
    void testGenerateOrValidateTempPayrollId_InactiveEmployeePhoneReOnboarding() {
        when(employeeRepository.findById(100)).thenReturn(Optional.of(hrEmployee));
        basicInfo.setTempPayrollId(null);
        
        lenient().when(skillTestDetailsRepository.findActiveByAadhaarNo(anyLong())).thenReturn(Optional.empty());
        lenient().when(empDetailsRepository.findByAdhaar_no(anyLong())).thenReturn(Optional.empty());
        lenient().when(skillTestDetailsRepository.findActiveByContactNumber(anyLong())).thenReturn(Optional.empty());
        
        Employee inactiveEmp = new Employee();
        inactiveEmp.setEmp_id(1700);
        inactiveEmp.setIs_active(0);
        when(employeeRepository.findByPrimary_mobile_no(9876543210L)).thenReturn(Optional.of(inactiveEmp));
        
        // Mock ID generation
        when(skillTestDetailsRepository.findMaxTempPayrollIdByKey(anyString())).thenReturn(null);
        when(employeeRepository.findMaxTempPayrollIdByKey(anyString())).thenReturn(null);
        
        // Orchestration
        Employee newEmp = new Employee();
        newEmp.setEmp_id(1800);
        when(entityPreparationService.prepareEmployeeEntity(any())).thenReturn(newEmp);
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Incompleted")).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        when(entityPreparationService.prepareEmpDetailsEntity(any(), any(), any(), any())).thenReturn(new EmpDetails());
        when(entityPreparationService.prepareEmpPfDetailsEntity(any(), any(), any())).thenReturn(new EmpPfDetails());
        when(employeeRepository.save(any())).thenReturn(newEmp);
        
        TempPayrollIdResponseDTO result = onboardingService.generateOrValidateTempPayrollId(100, basicInfo);
        assertEquals("TEMP1010001", result.getTempPayrollId());
    }

    @Test
    void testGenerateOrValidateTempPayrollId_Update_DetailsFoundByEmail_Inactive() {
        when(employeeRepository.findById(100)).thenReturn(Optional.of(hrEmployee));
        basicInfo.setTempPayrollId("TEMP1010001");
        
        Employee existingEmp = new Employee();
        existingEmp.setEmp_id(1900);
        when(employeeRepository.findByTempPayrollId(anyString())).thenReturn(Optional.of(existingEmp));
        when(employeeRepository.save(any())).thenReturn(existingEmp);

        when(empDetailsRepository.findByEmployeeId(1900)).thenReturn(Optional.empty());
        
        EmpDetails preparedDetails = new EmpDetails();
        preparedDetails.setPersonal_email("inactive_update@test.com");
        when(entityPreparationService.prepareEmpDetailsEntity(any(), any(), any(), any())).thenReturn(preparedDetails);

        // Found EmpDetails belongs to an INACTIVE employee
        Employee inactiveEmp = new Employee();
        inactiveEmp.setEmp_id(1901);
        inactiveEmp.setIs_active(0);
        EmpDetails foundByEmail = new EmpDetails();
        foundByEmail.setEmployee_id(inactiveEmp);
        when(empDetailsRepository.findByPersonal_email("inactive_update@test.com")).thenReturn(Optional.of(foundByEmail));

        onboardingService.generateOrValidateTempPayrollId(100, basicInfo);
        verify(empDetailsRepository).save(foundByEmail);
    }
}
