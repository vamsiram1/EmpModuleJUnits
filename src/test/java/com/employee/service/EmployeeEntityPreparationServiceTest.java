package com.employee.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.employee.dto.AddressInfoDTO;
import com.employee.dto.BasicInfoDTO;
import com.employee.entity.*;
import com.employee.exception.ResourceNotFoundException;
import com.employee.repository.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeEntityPreparationServiceTest {

    @Mock private CountryRepository countryRepository;
    @Mock private StateRepository stateRepository;
    @Mock private CityRepository cityRepository;
    @Mock private RelationRepository relationRepository;
    @Mock private GenderRepository genderRepository;
    @Mock private BloodGroupRepository bloodGroupRepository;
    @Mock private EmpDocTypeRepository empDocTypeRepository;
    @Mock private QualificationRepository qualificationRepository;
    @Mock private QualificationDegreeRepository qualificationDegreeRepository;
    @Mock private EmployeeRepository employeeRepository;
    @Mock private EmpaddressInfoRepository empaddressInfoRepository;
    @Mock private EmpFamilyDetailsRepository empFamilyDetailsRepository;
    @Mock private EmpExperienceDetailsRepository empExperienceDetailsRepository;
    @Mock private EmpQualificationRepository empQualificationRepository;
    @Mock private EmpDocumentsRepository empDocumentsRepository;
    @Mock private BankDetailsRepository bankDetailsRepository;
    @Mock private CampusRepository campusRepository;
    @Mock private DepartmentRepository departmentRepository;
    @Mock private DesignationRepository designationRepository;
    @Mock private EmployeeTypeRepository employeeTypeRepository;
    @Mock private EmployeeCheckListStatusRepository employeeCheckListStatusRepository;
    @Mock private EmployeeStatusRepository employeeStatusRepository;
    @Mock private CasteRepository casteRepository;
    @Mock private RelegionRepository relegionRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private MaritalStatusRepository maritalStatusRepository;
    @Mock private WorkingModeRepository workingModeRepository;
    @Mock private JoiningAsRepository joiningAsRepository;
    @Mock private ModeOfHiringRepository modeOfHiringRepository;
    @Mock private EmpPaymentTypeRepository empPaymentTypeRepository;
    @Mock private OccupationRepository occupationRepository;
    @Mock private OrgBankRepository orgBankRepository;
    @Mock private OrgBankBranchRepository orgBankBranchRepository;
    @Mock private EmpChequeDetailsRepository empChequeDetailsRepository;
    @Mock private BuildingRepository buildingRepository;

    @InjectMocks
    private EmployeeEntityPreparationService preparationService;

    private BasicInfoDTO basicInfo;
    private Employee employee;

    @BeforeEach
    void setUp() {
        basicInfo = new BasicInfoDTO();
        basicInfo.setPrimaryMobileNo(9876543210L); // Set default to avoid NPE during unboxing in Employee entity
        employee = new Employee();
        employee.setEmp_id(1);
    }

    // --- prepareEmpPfDetailsEntity Tests ---

    @Test
    void testPrepareEmpPfDetailsEntity_NullBasicInfo() {
        assertNull(preparationService.prepareEmpPfDetailsEntity(null, employee, 1));
    }

    @Test
    void testPrepareEmpPfDetailsEntity_NoUanNoEsi() {
        basicInfo.setPreUanNum(null);
        basicInfo.setPreEsiNum(null);
        assertNull(preparationService.prepareEmpPfDetailsEntity(basicInfo, employee, 1));
    }

    @Test
    void testPrepareEmpPfDetailsEntity_Success() {
        basicInfo.setPreEsiNum(123456789L);
        EmpPfDetails result = preparationService.prepareEmpPfDetailsEntity(basicInfo, employee, 100);
        assertNotNull(result);
        assertEquals(123456789L, result.getPre_esi_no());
        assertEquals(100, result.getCreated_by());
    }

    @Test
    void testPrepareEmpPfDetailsEntity_FallbackCreatedBy() {
        basicInfo.setPreEsiNum(123456789L);
        employee.setCreated_by(200);
        EmpPfDetails result = preparationService.prepareEmpPfDetailsEntity(basicInfo, employee, null);
        assertNotNull(result);
        assertEquals(200, result.getCreated_by());
    }

    @Test
    void testPrepareEmpPfDetailsEntity_ExceptionNoCreatedBy() {
        basicInfo.setPreEsiNum(123456789L);
        employee.setCreated_by(null);
        assertThrows(ResourceNotFoundException.class, () -> 
            preparationService.prepareEmpPfDetailsEntity(basicInfo, employee, null));
    }

    // --- prepareEmployeeEntity Tests ---

    @Test
    void testPrepareEmployeeEntity_NullBasicInfo() {
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmployeeEntity(null));
    }

    @Test
    void testPrepareEmployeeEntity_BasicSuccess() {
        basicInfo.setFirstName("John");
        basicInfo.setLastName("Doe");
        basicInfo.setSscNo(1234567890L);
        basicInfo.setCreatedBy(1);
        
        // Mock status lookups (required for every call)
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        lenient().when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO"))
            .thenReturn(Optional.of(status));
        
        EmployeeStatus empStatus = new EmployeeStatus();
        lenient().when(employeeStatusRepository.findByStatusNameAndIsActive("Current", 1))
            .thenReturn(Optional.of(empStatus));

        Employee result = preparationService.prepareEmployeeEntity(basicInfo);
        
        assertNotNull(result);
        assertEquals("John", result.getFirst_name());
        assertEquals("Doe", result.getLast_name());
        assertEquals(1234567890L, result.getSsc_no());
        assertEquals(1, result.getCreated_by());
    }

    @Test
    void testPrepareEmployeeEntity_FullSuccess() {
        basicInfo.setFirstName("John");
        basicInfo.setCampusId(1);
        basicInfo.setBuildingId(1);
        basicInfo.setGenderId(1);
        basicInfo.setCategoryId(1);
        basicInfo.setEmpTypeId(1);
        basicInfo.setQualificationId(1);
        basicInfo.setEmpWorkModeId(1);
        basicInfo.setModeOfHiringId(1);
        basicInfo.setReferenceEmpId(2);
        basicInfo.setHiredByEmpId(3);
        basicInfo.setManagerId(4);
        basicInfo.setReportingManagerId(5);
        basicInfo.setPreChaitanyaId(6);

        // Mock all repos
        when(campusRepository.findByCampusIdAndIsActive(1, 1)).thenReturn(Optional.of(new Campus()));
        Building building = new Building(); building.setIsActive(1);
        when(buildingRepository.findById(1)).thenReturn(Optional.of(building));
        when(genderRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new Gender()));
        when(categoryRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new Category()));
        when(employeeTypeRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmployeeType()));
        when(qualificationRepository.findById(1)).thenReturn(Optional.of(new Qualification()));
        when(workingModeRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new WoringMode()));
        when(modeOfHiringRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new ModeOfHiring()));
        
        Employee ref = new Employee(); ref.setEmp_id(2);
        when(employeeRepository.findByIdAndIs_active(2, 1)).thenReturn(Optional.of(ref));
        Employee hired = new Employee(); hired.setEmp_id(3);
        when(employeeRepository.findByIdAndIs_active(3, 1)).thenReturn(Optional.of(hired));
        Employee manager = new Employee(); manager.setEmp_id(4);
        when(employeeRepository.findByIdAndIs_active(4, 1)).thenReturn(Optional.of(manager));
        Employee reporter = new Employee(); reporter.setEmp_id(5);
        when(employeeRepository.findByIdAndIs_active(5, 1)).thenReturn(Optional.of(reporter));
        
        Employee preChai = new Employee(); preChai.setEmp_id(6);
        when(employeeRepository.findByIdAndIs_active(6, 0)).thenReturn(Optional.of(preChai));

        lenient().when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO"))
            .thenReturn(Optional.of(new EmployeeCheckListStatus()));
        lenient().when(employeeStatusRepository.findByStatusNameAndIsActive("Current", 1))
            .thenReturn(Optional.of(new EmployeeStatus()));

        Employee result = preparationService.prepareEmployeeEntity(basicInfo);
        assertNotNull(result);
        assertEquals("6", result.getPre_chaitanya_id());
    }

    @Test
    void testPrepareEmployeeEntity_JoinTypes() {
        // Mock status lookups
        lenient().when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO"))
            .thenReturn(Optional.of(new EmployeeCheckListStatus()));
        lenient().when(employeeStatusRepository.findByStatusNameAndIsActive("Current", 1))
            .thenReturn(Optional.of(new EmployeeStatus()));
        when(joiningAsRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new JoiningAs()));

        // Type 3: Replacement
        basicInfo.setJoinTypeId(3);
        basicInfo.setReplacedByEmpId(10);
        Employee replaced = new Employee(); replaced.setEmp_id(10);
        when(employeeRepository.findById(10)).thenReturn(Optional.of(replaced));
        
        Employee resReplacement = preparationService.prepareEmployeeEntity(basicInfo);
        assertNotNull(resReplacement.getEmployee_replaceby_id());

        // Type 4: Contract
        basicInfo.setJoinTypeId(4);
        java.sql.Date joinDate = java.sql.Date.valueOf("2023-01-01");
        basicInfo.setDateOfJoin(joinDate);
        Employee resContract = preparationService.prepareEmployeeEntity(basicInfo);
        assertNotNull(resContract.getContract_start_date());
        assertNotNull(resContract.getContract_end_date());
    }

    @Test
    void testPrepareEmployeeEntity_ReplacementMissingError() {
        basicInfo.setJoinTypeId(3);
        basicInfo.setReplacedByEmpId(null);
        when(joiningAsRepository.findByIdAndIsActive(3, 1)).thenReturn(Optional.of(new JoiningAs()));
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmployeeEntity(basicInfo));
    }

    // --- prepareEmpDetailsEntity Tests ---

    @Test
    void testPrepareEmpDetailsEntity_Success() {
        basicInfo.setAdhaarName("John Doe");
        basicInfo.setEmergencyPhNo("9876543210");
        basicInfo.setBloodGroupId(1);
        basicInfo.setCasteId(1);
        basicInfo.setReligionId(1);
        basicInfo.setMaritalStatusId(1);
        basicInfo.setFatherName("Father");
        basicInfo.setUanNo(123456789012L);

        when(bloodGroupRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new BloodGroup()));
        when(casteRepository.findById(1)).thenReturn(Optional.of(new Caste()));
        when(relegionRepository.findById(1)).thenReturn(Optional.of(new Religion()));
        when(maritalStatusRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new MaritalStatus()));

        EmpDetails result = preparationService.prepareEmpDetailsEntity(basicInfo, null, employee, 1);
        assertNotNull(result);
        assertEquals("John Doe", result.getAdhaar_name());
        assertEquals("Father", result.getFatherName());
    }

    @Test
    void testPrepareEmpDetailsEntity_MissingMandatory() {
        // Missing Emergency Ph
        basicInfo.setEmergencyPhNo(null);
        assertThrows(ResourceNotFoundException.class, () -> 
            preparationService.prepareEmpDetailsEntity(basicInfo, null, employee, 1));
        
        // Missing BloodGroup
        basicInfo.setEmergencyPhNo("123");
        basicInfo.setBloodGroupId(null);
        assertThrows(ResourceNotFoundException.class, () -> 
            preparationService.prepareEmpDetailsEntity(basicInfo, null, employee, 1));
    }

    // --- updateEmployeeEntity Tests ---

    @Test
    void testUpdateEmployeeEntity_Success() {
        basicInfo.setFirstName("NewName");
        basicInfo.setCampusId(1);
        when(campusRepository.findByCampusIdAndIsActive(1, 1)).thenReturn(Optional.of(new Campus()));
        when(employeeStatusRepository.findByStatusNameAndIsActive("Current", 1))
            .thenReturn(Optional.of(new EmployeeStatus()));

        preparationService.updateEmployeeEntity(employee, basicInfo);
        assertEquals("NewName", employee.getFirst_name());
    }

    @Test
    void testUpdateEmployeeEntity_JoinType3Success() {
        basicInfo.setJoinTypeId(3);
        basicInfo.setReplacedByEmpId(10);
        when(joiningAsRepository.findByIdAndIsActive(3, 1)).thenReturn(Optional.of(new JoiningAs()));
        when(employeeRepository.findById(10)).thenReturn(Optional.of(new Employee()));
        when(employeeStatusRepository.findByStatusNameAndIsActive("Current", 1))
            .thenReturn(Optional.of(new EmployeeStatus()));

        preparationService.updateEmployeeEntity(employee, basicInfo);
        assertNotNull(employee.getEmployee_replaceby_id());
    }

    // --- updateEmpDetailsFields Tests ---

    @Test
    void testUpdateEmpDetailsFields_AllBranches() {
        EmpDetails target = new EmpDetails();
        EmpDetails source = new EmpDetails();
        
        // Set ALL fields in source that are actually used in the service
        source.setAdhaar_name("AN");
        source.setFatherName("FN");
        source.setEmergency_ph_no("1");
        source.setPersonal_email("E");
        source.setUanNo(3L);
        source.setPancard_no("PA");
        source.setAdhaar_no(5L);
        source.setAdhaar_enrolment_no("EN");
        source.setStatus("S");
        source.setIs_active(1);
        source.setDate_of_birth(java.sql.Date.valueOf("2000-01-01"));
        source.setRelation_id(new Relation());
        source.setBloodGroup_id(new BloodGroup());
        source.setCaste_id(new Caste());
        source.setReligion_id(new Religion());
        source.setMarital_status_id(new MaritalStatus());
        
        preparationService.updateEmpDetailsFields(target, source);
        assertEquals("AN", target.getAdhaar_name());
        assertEquals("FN", target.getFatherName());
        assertEquals(5L, target.getAdhaar_no());
        assertEquals(1, target.getIs_active());
        assertNotNull(target.getDate_of_birth());
        
        // Test with null source fields (should not overwrite)
        EmpDetails target2 = new EmpDetails();
        target2.setAdhaar_name("Old");
        EmpDetails emptySource = new EmpDetails();
        preparationService.updateEmpDetailsFields(target2, emptySource);
        assertEquals("Old", target2.getAdhaar_name());
    }

    @Test
    void testUpdateEmpDetailsFieldsExceptEmail_AllBranches() {
        EmpDetails target = new EmpDetails();
        target.setPersonal_email("OldE");
        EmpDetails source = new EmpDetails();
        source.setAdhaar_name("AN");
        source.setPersonal_email("NewE");
        source.setFatherName("FN");
        source.setUanNo(10L);
        source.setDate_of_birth(java.sql.Date.valueOf("2000-01-01"));
        source.setAdhaar_no(1L);
        source.setPancard_no("PA");
        source.setAdhaar_enrolment_no("EN");
        source.setRelation_id(new Relation());
        
        preparationService.updateEmpDetailsFieldsExceptEmail(target, source);
        assertEquals("AN", target.getAdhaar_name());
        assertEquals("OldE", target.getPersonal_email()); // Email should NOT be updated
        assertEquals("FN", target.getFatherName());
        assertEquals(10L, target.getUanNo());
        assertNotNull(target.getDate_of_birth());
        
        // Null source
        EmpDetails target2 = new EmpDetails();
        target2.setAdhaar_name("Old");
        preparationService.updateEmpDetailsFieldsExceptEmail(target2, new EmpDetails());
        assertEquals("Old", target2.getAdhaar_name());
    }

    // --- Additional Branch Coverage Tests ---

    @Test
    void testPrepareEmployeeEntity_SscNotAvailable() {
        basicInfo.setSscNotAvailable(true);
        when(employeeCheckListStatusRepository.findByCheck_app_status_name(anyString())).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        when(employeeStatusRepository.findByStatusNameAndIsActive(anyString(), anyInt())).thenReturn(Optional.of(new EmployeeStatus()));
        
        Employee result = preparationService.prepareEmployeeEntity(basicInfo);
        assertNull(result.getSsc_no());
    }

    @Test
    void testPrepareEmployeeEntity_BuildingInactive() {
        basicInfo.setBuildingId(1);
        Building building = new Building();
        building.setIsActive(0); // Inactive
        when(buildingRepository.findById(1)).thenReturn(Optional.of(building));
        
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmployeeEntity(basicInfo));
    }

    @Test
    void testPrepareEmployeeEntity_OptionalEntitiesNotFound() {
        lenient().when(employeeCheckListStatusRepository.findByCheck_app_status_name(anyString())).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        lenient().when(employeeStatusRepository.findByStatusNameAndIsActive(anyString(), anyInt())).thenReturn(Optional.of(new EmployeeStatus()));

        // Campus not found
        basicInfo.setCampusId(1);
        when(campusRepository.findByCampusIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmployeeEntity(basicInfo));
        
        // Reset and test Gender not found
        basicInfo.setCampusId(null);
        basicInfo.setGenderId(1);
        when(genderRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmployeeEntity(basicInfo));
    }

    @Test
    void testPrepareEmployeeEntity_ContractDateFallback() {
        lenient().when(employeeCheckListStatusRepository.findByCheck_app_status_name(anyString())).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        lenient().when(employeeStatusRepository.findByStatusNameAndIsActive(anyString(), anyInt())).thenReturn(Optional.of(new EmployeeStatus()));
        lenient().when(joiningAsRepository.findByIdAndIsActive(4, 1)).thenReturn(Optional.of(new JoiningAs()));

        basicInfo.setJoinTypeId(4);
        basicInfo.setDateOfJoin(java.sql.Date.valueOf("2023-01-01"));
        basicInfo.setContractStartDate(null);
        basicInfo.setContractEndDate(null);

        Employee result = preparationService.prepareEmployeeEntity(basicInfo);
        assertEquals(basicInfo.getDateOfJoin(), result.getContract_start_date());
        assertNotNull(result.getContract_end_date());
    }

    @Test
    void testUpdateEmployeeEntity_VariousBranches() {
        Employee emp = new Employee();
        BasicInfoDTO dto = new BasicInfoDTO();
        lenient().when(employeeStatusRepository.findByStatusNameAndIsActive(anyString(), anyInt()))
            .thenReturn(Optional.of(new EmployeeStatus()));
        
        // Campus update
        dto.setCampusId(1);
        when(campusRepository.findByCampusIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.updateEmployeeEntity(emp, dto));

        // Building Inactive
        dto.setCampusId(null);
        dto.setBuildingId(1);
        Building b = new Building(); b.setIsActive(0);
        when(buildingRepository.findById(1)).thenReturn(Optional.of(b));
        assertThrows(ResourceNotFoundException.class, () -> preparationService.updateEmployeeEntity(emp, dto));
        
        // Replacement missing
        dto.setBuildingId(null);
        dto.setJoinTypeId(3);
        dto.setReplacedByEmpId(null);
        when(joiningAsRepository.findByIdAndIsActive(3, 1)).thenReturn(Optional.of(new JoiningAs()));
        assertThrows(ResourceNotFoundException.class, () -> preparationService.updateEmployeeEntity(emp, dto));
    }

    @Test
    void testPrepareEmpDetailsEntity_CreatedByFallback() {
        basicInfo.setEmergencyPhNo("123");
        basicInfo.setBloodGroupId(1);
        basicInfo.setCasteId(1);
        basicInfo.setReligionId(1);
        basicInfo.setMaritalStatusId(1);
        basicInfo.setFatherName("F");
        basicInfo.setUanNo(1L);

        when(bloodGroupRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new BloodGroup()));
        when(casteRepository.findById(1)).thenReturn(Optional.of(new Caste()));
        when(relegionRepository.findById(1)).thenReturn(Optional.of(new Religion()));
        when(maritalStatusRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new MaritalStatus()));

        // Fallback to employee's createdBy
        employee.setCreated_by(500);
        EmpDetails result = preparationService.prepareEmpDetailsEntity(basicInfo, null, employee, null);
        assertEquals(500, result.getCreated_by());
        
        // Exception case: no createdBy at all
        employee.setCreated_by(null);
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmpDetailsEntity(basicInfo, null, employee, null));
    }

    @Test
    void testPrepareEmployeeEntity_AllRepoExceptions() {
        lenient().when(employeeCheckListStatusRepository.findByCheck_app_status_name(anyString())).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        lenient().when(employeeStatusRepository.findByStatusNameAndIsActive(anyString(), anyInt())).thenReturn(Optional.of(new EmployeeStatus()));

        BasicInfoDTO dto = new BasicInfoDTO();
        dto.setPrimaryMobileNo(1L);

        // Building not found
        dto.setBuildingId(1);
        when(buildingRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmployeeEntity(dto));
        dto.setBuildingId(null);

        // Category not found
        dto.setCategoryId(1);
        when(categoryRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmployeeEntity(dto));
        dto.setCategoryId(null);

        // EmployeeType not found
        dto.setEmpTypeId(1);
        when(employeeTypeRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmployeeEntity(dto));
        dto.setEmpTypeId(null);

        // Qualification not found
        dto.setQualificationId(1);
        when(qualificationRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmployeeEntity(dto));
        dto.setQualificationId(null);

        // WorkingMode not found
        dto.setEmpWorkModeId(1);
        when(workingModeRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmployeeEntity(dto));
        dto.setEmpWorkModeId(null);

        // JoiningAs not found
        dto.setJoinTypeId(1);
        when(joiningAsRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmployeeEntity(dto));
        dto.setJoinTypeId(null);
        
        // ModeOfHiring not found
        dto.setModeOfHiringId(1);
        when(modeOfHiringRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmployeeEntity(dto));
        dto.setModeOfHiringId(null);
    }

    @Test
    void testPrepareEmployeeEntity_ReferenceReposNotFound() {
        lenient().when(employeeCheckListStatusRepository.findByCheck_app_status_name(anyString())).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        lenient().when(employeeStatusRepository.findByStatusNameAndIsActive(anyString(), anyInt())).thenReturn(Optional.of(new EmployeeStatus()));
        BasicInfoDTO dto = new BasicInfoDTO();
        dto.setPrimaryMobileNo(1L);

        // Reference Emp not found
        dto.setReferenceEmpId(1);
        when(employeeRepository.findByIdAndIs_active(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmployeeEntity(dto));
        dto.setReferenceEmpId(null);

        // Hired By not found
        dto.setHiredByEmpId(1);
        when(employeeRepository.findByIdAndIs_active(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmployeeEntity(dto));
        dto.setHiredByEmpId(null);

        // Manager not found
        dto.setManagerId(1);
        when(employeeRepository.findByIdAndIs_active(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmployeeEntity(dto));
        dto.setManagerId(null);

        // Reporting Manager not found
        dto.setReportingManagerId(1);
        when(employeeRepository.findByIdAndIs_active(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmployeeEntity(dto));
        dto.setReportingManagerId(null);

        // PreChaitanya not found
        dto.setPreChaitanyaId(1);
        when(employeeRepository.findByIdAndIs_active(1, 0)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmployeeEntity(dto));
    }

    @Test
    void testPrepareEmpDetailsEntity_RepoNotFoundBranches() {
        basicInfo.setEmergencyPhNo("123");
        basicInfo.setBloodGroupId(1);
        basicInfo.setCasteId(1);
        basicInfo.setReligionId(1);
        basicInfo.setMaritalStatusId(1);
        basicInfo.setFatherName("F");
        basicInfo.setUanNo(1L);

        // BloodGroup not found
        when(bloodGroupRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmpDetailsEntity(basicInfo, null, employee, 1));
        when(bloodGroupRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new BloodGroup()));

        // Caste not found
        when(casteRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmpDetailsEntity(basicInfo, null, employee, 1));
        when(casteRepository.findById(1)).thenReturn(Optional.of(new Caste()));

        // Religion not found
        when(relegionRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmpDetailsEntity(basicInfo, null, employee, 1));
        when(relegionRepository.findById(1)).thenReturn(Optional.of(new Religion()));

        // MaritalStatus not found
        when(maritalStatusRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmpDetailsEntity(basicInfo, null, employee, 1));
    }

    @Test
    void testUpdateEmployeeEntity_FullSuccess() {
        lenient().when(employeeStatusRepository.findByStatusNameAndIsActive(anyString(), anyInt()))
            .thenReturn(Optional.of(new EmployeeStatus()));
        
        BasicInfoDTO dto = new BasicInfoDTO();
        dto.setFirstName("New");
        dto.setLastName("Name");
        dto.setCampusId(1);
        dto.setBuildingId(1);
        dto.setGenderId(1);
        dto.setCategoryId(1);
        dto.setEmpTypeId(1);
        dto.setQualificationId(1);
        dto.setEmpWorkModeId(1);
        dto.setJoinTypeId(4);
        dto.setReferenceEmpId(2);
        dto.setHiredByEmpId(3);
        dto.setManagerId(4);
        dto.setReportingManagerId(5);
        dto.setPreChaitanyaId(6);

        lenient().when(campusRepository.findByCampusIdAndIsActive(1, 1)).thenReturn(Optional.of(new Campus()));
        Building b = new Building(); b.setIsActive(1);
        lenient().when(buildingRepository.findById(1)).thenReturn(Optional.of(b));
        lenient().when(genderRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new Gender()));
        lenient().when(categoryRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new Category()));
        lenient().when(employeeTypeRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmployeeType()));
        lenient().when(qualificationRepository.findById(1)).thenReturn(Optional.of(new Qualification()));
        lenient().when(workingModeRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new WoringMode()));
        lenient().when(joiningAsRepository.findByIdAndIsActive(4, 1)).thenReturn(Optional.of(new JoiningAs()));
        lenient().when(modeOfHiringRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new ModeOfHiring()));
        
        lenient().when(employeeRepository.findByIdAndIs_active(2, 1)).thenReturn(Optional.of(new Employee()));
        lenient().when(employeeRepository.findByIdAndIs_active(3, 1)).thenReturn(Optional.of(new Employee()));
        lenient().when(employeeRepository.findByIdAndIs_active(4, 1)).thenReturn(Optional.of(new Employee()));
        lenient().when(employeeRepository.findByIdAndIs_active(5, 1)).thenReturn(Optional.of(new Employee()));
        Employee pre = new Employee(); pre.setEmp_id(6);
        lenient().when(employeeRepository.findByIdAndIs_active(6, 0)).thenReturn(Optional.of(pre));

        preparationService.updateEmployeeEntity(employee, dto);
        assertEquals("New", employee.getFirst_name());
        assertEquals("6", employee.getPre_chaitanya_id());
    }

    @Test
    void testUpdateEmployeeEntity_RepoExceptionsBulk() {
        lenient().when(employeeStatusRepository.findByStatusNameAndIsActive(anyString(), anyInt()))
            .thenReturn(Optional.of(new EmployeeStatus()));
        BasicInfoDTO dto = new BasicInfoDTO();

        // Building not active
        dto.setBuildingId(1);
        Building b = new Building(); b.setIsActive(0);
        when(buildingRepository.findById(1)).thenReturn(Optional.of(b));
        assertThrows(ResourceNotFoundException.class, () -> preparationService.updateEmployeeEntity(employee, dto));
        dto.setBuildingId(null);

        // Gender not found
        dto.setGenderId(1);
        when(genderRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.updateEmployeeEntity(employee, dto));
        dto.setGenderId(null);

        // Category not found
        dto.setCategoryId(1);
        when(categoryRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.updateEmployeeEntity(employee, dto));
        dto.setCategoryId(null);

        // Type not found
        dto.setEmpTypeId(1);
        when(employeeTypeRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.updateEmployeeEntity(employee, dto));
        dto.setEmpTypeId(null);

        // Qualification not found
        dto.setQualificationId(1);
        when(qualificationRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.updateEmployeeEntity(employee, dto));
        dto.setQualificationId(null);

        // JoinType not found
        dto.setJoinTypeId(1);
        when(joiningAsRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.updateEmployeeEntity(employee, dto));
        dto.setJoinTypeId(null);

        // Hiring not found
        dto.setModeOfHiringId(1);
        when(modeOfHiringRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.updateEmployeeEntity(employee, dto));
    }

    @Test
    void testUpdateEmployeeEntity_ReferenceReposExceptions() {
        lenient().when(employeeStatusRepository.findByStatusNameAndIsActive(anyString(), anyInt()))
            .thenReturn(Optional.of(new EmployeeStatus()));
        BasicInfoDTO dto = new BasicInfoDTO();

        // Reference Emp
        dto.setReferenceEmpId(1);
        when(employeeRepository.findByIdAndIs_active(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.updateEmployeeEntity(employee, dto));
        dto.setReferenceEmpId(null);

        // Hired By
        dto.setHiredByEmpId(1);
        when(employeeRepository.findByIdAndIs_active(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.updateEmployeeEntity(employee, dto));
        dto.setHiredByEmpId(null);

        // Manager
        dto.setManagerId(1);
        when(employeeRepository.findByIdAndIs_active(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.updateEmployeeEntity(employee, dto));
        dto.setManagerId(null);

        // Reporting
        dto.setReportingManagerId(1);
        when(employeeRepository.findByIdAndIs_active(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.updateEmployeeEntity(employee, dto));
        dto.setReportingManagerId(null);

        // PreChai
        dto.setPreChaitanyaId(1);
        when(employeeRepository.findByIdAndIs_active(1, 0)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> preparationService.updateEmployeeEntity(employee, dto));
    }

    @Test
    void testUpdateEmployeeEntity_ZeroIds() {
        lenient().when(employeeStatusRepository.findByStatusNameAndIsActive(anyString(), anyInt()))
            .thenReturn(Optional.of(new EmployeeStatus()));

        BasicInfoDTO dto = new BasicInfoDTO();
        // Set IDs to 0 only for those that check > 0 in updateEmployeeEntity
        dto.setBuildingId(0);
        dto.setReferenceEmpId(0);
        dto.setHiredByEmpId(0);
        dto.setManagerId(0);
        dto.setReportingManagerId(0);
        dto.setPreChaitanyaId(0);

        // Others only check != null, so leave them null to hit skip branch
        dto.setCampusId(null);
        dto.setGenderId(null);
        dto.setCategoryId(null);
        dto.setEmpTypeId(null);
        dto.setQualificationId(null);
        dto.setEmpWorkModeId(null);
        dto.setJoinTypeId(null);
        dto.setModeOfHiringId(null);

        preparationService.updateEmployeeEntity(employee, dto);
        verify(employeeRepository, never()).findByIdAndIs_active(anyInt(), anyInt());
        verify(campusRepository, never()).findByCampusIdAndIsActive(anyInt(), anyInt());
    }

    @Test
    void testPrepareEmployeeEntity_ZeroIds() {
        lenient().when(employeeCheckListStatusRepository.findByCheck_app_status_name(anyString())).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        lenient().when(employeeStatusRepository.findByStatusNameAndIsActive(anyString(), anyInt())).thenReturn(Optional.of(new EmployeeStatus()));

        BasicInfoDTO dto = new BasicInfoDTO();
        dto.setPrimaryMobileNo(1L);
        // IDs that check > 0 in prepareEmployeeEntity
        dto.setBuildingId(0);
        dto.setReferenceEmpId(0);
        dto.setHiredByEmpId(0);
        dto.setManagerId(0);
        dto.setReportingManagerId(0);
        dto.setPreChaitanyaId(0);

        // Others only check != null
        dto.setCampusId(null);
        dto.setGenderId(null);
        dto.setCategoryId(null);
        dto.setEmpTypeId(null);
        dto.setQualificationId(null);
        dto.setEmpWorkModeId(null);
        dto.setJoinTypeId(null);
        
        dto.setSscNotAvailable(false); 

        preparationService.prepareEmployeeEntity(dto);
        verify(employeeRepository, never()).findByIdAndIs_active(anyInt(), anyInt());
    }

    @Test
    void testPrepareEmployeeEntity_ReplacementBranches() {
        lenient().when(employeeCheckListStatusRepository.findByCheck_app_status_name(anyString())).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        lenient().when(employeeStatusRepository.findByStatusNameAndIsActive(anyString(), anyInt())).thenReturn(Optional.of(new EmployeeStatus()));
        when(joiningAsRepository.findByIdAndIsActive(3, 1)).thenReturn(Optional.of(new JoiningAs()));

        BasicInfoDTO dto = new BasicInfoDTO();
        dto.setPrimaryMobileNo(1L);
        dto.setJoinTypeId(3);
        
        // Case 1: Replacement but no ID
        dto.setReplacedByEmpId(null);
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmployeeEntity(dto));

        // Case 2: Replacement with ID 0
        dto.setReplacedByEmpId(0);
        assertThrows(ResourceNotFoundException.class, () -> preparationService.prepareEmployeeEntity(dto));

        // Case 3: Replacement with valid ID
        dto.setReplacedByEmpId(10);
        when(employeeRepository.findById(10)).thenReturn(Optional.of(new Employee()));
        preparationService.prepareEmployeeEntity(dto);
    }

    @Test
    void testPrepareEmployeeEntity_JoinType1WithReplacement() {
        lenient().when(employeeCheckListStatusRepository.findByCheck_app_status_name(anyString())).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        lenient().when(employeeStatusRepository.findByStatusNameAndIsActive(anyString(), anyInt())).thenReturn(Optional.of(new EmployeeStatus()));
        when(joiningAsRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new JoiningAs()));

        BasicInfoDTO dto = new BasicInfoDTO();
        dto.setPrimaryMobileNo(1L);
        dto.setJoinTypeId(1);
        dto.setReplacedByEmpId(10);
        when(employeeRepository.findById(10)).thenReturn(Optional.of(new Employee()));

        preparationService.prepareEmployeeEntity(dto);
        verify(employeeRepository).findById(10);
    }

    @Test
    void testPrepareEmployeeEntity_JoinType4AllBranches() {
        lenient().when(employeeCheckListStatusRepository.findByCheck_app_status_name(anyString())).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        lenient().when(employeeStatusRepository.findByStatusNameAndIsActive(anyString(), anyInt())).thenReturn(Optional.of(new EmployeeStatus()));
        when(joiningAsRepository.findByIdAndIsActive(4, 1)).thenReturn(Optional.of(new JoiningAs()));

        BasicInfoDTO dto = new BasicInfoDTO();
        dto.setPrimaryMobileNo(1L);
        dto.setJoinTypeId(4);
        dto.setDateOfJoin(java.sql.Date.valueOf("2023-01-01"));
        
        // Branch 1: Contract dates present
        dto.setContractStartDate(java.sql.Date.valueOf("2023-02-01"));
        dto.setContractEndDate(java.sql.Date.valueOf("2024-02-01"));
        Employee emp1 = preparationService.prepareEmployeeEntity(dto);
        assertEquals(dto.getContractStartDate(), emp1.getContract_start_date());

        // Branch 2: Contract dates null
        dto.setContractStartDate(null);
        dto.setContractEndDate(null);
        Employee emp2 = preparationService.prepareEmployeeEntity(dto);
        assertEquals(dto.getDateOfJoin(), emp2.getContract_start_date());
    }
}
