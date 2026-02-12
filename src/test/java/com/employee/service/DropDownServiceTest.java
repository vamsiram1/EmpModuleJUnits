package com.employee.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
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

import com.employee.dto.CampusContactDTO;
import com.employee.dto.CampusDto;
import com.employee.dto.CmpsOrientationsDTO;
import com.employee.dto.Dgmdto;
import com.employee.dto.GenericDropdownDTO;
import com.employee.dto.OrganizationDTO;
import com.employee.entity.*;
import com.employee.repository.*;
import com.employee.repository.RoleRepository;

@ExtendWith(MockitoExtension.class)
public class DropDownServiceTest {

    @InjectMocks
    private DropDownService dropDownService;

    @Mock
    private MaritalStatusRepository maritalStatusRepo;
    @Mock
    private QualificationRepository qualificationRepo;
    @Mock
    private WorkingModeRepository workingModeRepo;
    @Mock
    private JoiningAsRepository joiningAsRepo;
    @Mock
    private ModeOfHiringRepository modeOfHiringRepo;
    @Mock
    private EmployeeTypeRepository employeeTypeRepo;
    @Mock
    private EmpPaymentTypeRepository employeePaymentTypeRepo;
    @Mock
    private DepartmentRepository departmentRepo;
    @Mock
    private DesignationRepository designationRepo;
    @Mock
    private CountryRepository countryRepo;
    @Mock
    private QualificationDegreeRepository qualificationDegreeRepo;
    @Mock
    private SubjectRepository subjectRepo;
    @Mock
    private GradeRepository gradeRepo;
    @Mock
    private CampusRepository campusRepository;
    @Mock
    private CostCenterRepository costCenterRepo;
    @Mock
    private StructureRepository structureRepo;
    @Mock
    private OrganizationRepository organizationRepo;
    @Mock
    private CmpsOrgRepository cmpsOrgRepository;
    @Mock
    private BuildingRepository buildingRepository;
    @Mock
    private StreamRepository streamRepository;
    @Mock
    private EmployeeLevelRepository empLevelRepository;
    @Mock
    private OrgBankRepository orgBankRepository;
    @Mock
    private OrgBankBranchRepository orgBankBranchRepository;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private CampusContactRepository campusContactRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private CityRepository cityRepository;
    @Mock
    private OccupationRepository occupationRepository;
    @Mock
    private OrientationRepository orientationRepository;
    @Mock
    private EmpAppCheckListDetlRepository empAppCheckListDetlRepository;
    @Mock
    private EmpDocTypeRepository empDocTypeRepository;
    @Mock
    private RelationRepository relationRepository;
    @Mock
    private CmpsOrientationRepository cmpsorientationRepository;
    @Mock
    private OrientationGroupRepository orientationGroupRepository;
    @Mock
    private BusinessTypeRepository businessTypeRepository;
    @Mock
    private RoleRepository roleRepository;

    @Test
    public void testGetMaritalStatusTypes() {
        MaritalStatus ms = new MaritalStatus();
        ms.setMarital_status_id(1);
        ms.setMarital_status_type("Married");
        when(maritalStatusRepo.findByIsActive(1)).thenReturn(Arrays.asList(ms));

        List<GenericDropdownDTO> result = dropDownService.getMaritalStatusTypes();
        assertEquals(1, result.size());
        assertEquals("Married", result.get(0).getName());
    }

    @Test
    public void testGetQualificationTypes() {
        Qualification q = new Qualification();
        q.setQualification_id(1);
        q.setQualification_name("B.Tech");
        when(qualificationRepo.findByIsActive(1)).thenReturn(Arrays.asList(q));

        List<GenericDropdownDTO> result = dropDownService.getQualificationTypes();
        assertEquals(1, result.size());
        assertEquals("B.Tech", result.get(0).getName());
    }

    @Test
    public void testGetWorkModeTypes() {
        WoringMode wm = new WoringMode();
        wm.setEmp_work_mode_id(1);
        wm.setWork_mode_type("Work From Home");
        when(workingModeRepo.findByIsActive(1)).thenReturn(Arrays.asList(wm));

        List<GenericDropdownDTO> result = dropDownService.getWorkModeTypes();
        assertEquals(1, result.size());
        assertEquals("Work From Home", result.get(0).getName());
    }

    @Test
    public void testGetJoinAsTypes() {
        JoiningAs ja = new JoiningAs();
        ja.setJoin_type_id(1);
        ja.setJoin_type("Fresher");
        when(joiningAsRepo.findByIsActive(1)).thenReturn(Arrays.asList(ja));

        List<GenericDropdownDTO> result = dropDownService.getJoinAsTypes();
        assertEquals(1, result.size());
        assertEquals("Fresher", result.get(0).getName());
    }

    @Test
    public void testGetModeOfHiringTypes() {
        ModeOfHiring mh = new ModeOfHiring();
        mh.setMode_of_hiring_id(1);
        mh.setMode_of_hiring_name("Direct");
        when(modeOfHiringRepo.findByIsActive(1)).thenReturn(Arrays.asList(mh));

        List<GenericDropdownDTO> result = dropDownService.getModeOfHiringTypes();
        assertEquals(1, result.size());
        assertEquals("Direct", result.get(0).getName());
    }

    @Test
    public void testGetEmployeeTypes() {
        EmployeeType et = new EmployeeType();
        et.setEmp_type_id(1);
        et.setEmp_type("Permanent");
        when(employeeTypeRepo.findByIsActive(1)).thenReturn(Arrays.asList(et));

        List<GenericDropdownDTO> result = dropDownService.getEmployeeTypes();
        assertEquals(1, result.size());
        assertEquals("Permanent", result.get(0).getName());
    }

    @Test
    public void testGetEmployeePaymentTypes() {
        EmpPaymentType pt = new EmpPaymentType();
        pt.setEmp_payment_type_id(1);
        pt.setPayment_type("Monthly");
        when(employeePaymentTypeRepo.findByIsActive(1)).thenReturn(Arrays.asList(pt));

        List<GenericDropdownDTO> result = dropDownService.getEmployeePaymentTypes();
        assertEquals(1, result.size());
        assertEquals("Monthly", result.get(0).getName());
    }

    @Test
    public void testGetActiveDepartmentsByEmpTypeId() {
        Department d = new Department();
        d.setDepartment_id(1);
        d.setDepartment_name("IT");
        when(departmentRepo.findByEmpTypeId_EmpTypeIdAndIsActive(1, 1)).thenReturn(Arrays.asList(d));

        List<GenericDropdownDTO> result = dropDownService.getDepartments(1);
        assertEquals(1, result.size());
        assertEquals("IT", result.get(0).getName());
    }

    @Test
    public void testGetDesignations() {
        Designation des = new Designation();
        des.setDesignation_id(1);
        des.setDesignation_name("Developer");
        when(designationRepo.findByDepartmentId_DepartmentIdAndIsActive(1, 1)).thenReturn(Arrays.asList(des));

        List<GenericDropdownDTO> result = dropDownService.getDesignations(1);
        assertEquals(1, result.size());
        assertEquals("Developer", result.get(0).getName());
    }

    @Test
    public void testGetCountries() {
        Country c = new Country();
        c.setCountryId(1);
        c.setCountryName("India");
        when(countryRepo.findAll()).thenReturn(Arrays.asList(c));

        List<GenericDropdownDTO> result = dropDownService.getCountries();
        assertEquals(1, result.size());
        assertEquals("India", result.get(0).getName());
    }

    @Test
    public void testGetDegrees() {
        QualificationDegree qd = new QualificationDegree();
        qd.setQualification_degree_id(1);
        qd.setDegree_name("MCA");
        when(qualificationDegreeRepo.findByQualification_QualificationIdAndIsActive(1, 1)).thenReturn(Arrays.asList(qd));

        List<GenericDropdownDTO> result = dropDownService.getDegrees(1);
        assertEquals(1, result.size());
        assertEquals("MCA", result.get(0).getName());
    }

    @Test
    public void testGetAllRelations() {
        Relation r = new Relation();
        when(relationRepository.findAll()).thenReturn(Arrays.asList(r));

        List<Relation> result = dropDownService.getAll();
        assertEquals(1, result.size());
    }

    @Test
    public void testGetSubjects() {
        Subject s = new Subject();
        s.setSubject_id(1);
        s.setSubject_name("Java");
        when(subjectRepo.findByIsActive(1)).thenReturn(Arrays.asList(s));

        List<GenericDropdownDTO> result = dropDownService.getSubjects();
        assertEquals(1, result.size());
        assertEquals("Java", result.get(0).getName());
    }

    @Test
    public void testGetActiveCampusById_Success() {
        CampusDto dto = new CampusDto();
        dto.setCampusId(1);
        when(campusRepository.findActiveCampusById(1)).thenReturn(Optional.of(dto));

        Building b = new Building();
        b.setBuildingId(10);
        b.setBuildingName("Main Building");
        when(buildingRepository.findMainBuildingByCampusId(1)).thenReturn(Optional.of(b));

        CampusDto result = dropDownService.getActiveCampusById(1);
        assertNotNull(result);
        assertEquals(10, result.getBuildingId());
        assertEquals("Main Building", result.getBuildingName());
    }

    @Test
    public void testGetActiveCampusById_NoMainBuilding() {
        CampusDto dto = new CampusDto();
        dto.setCampusId(1);
        when(campusRepository.findActiveCampusById(1)).thenReturn(Optional.of(dto));
        when(buildingRepository.findMainBuildingByCampusId(1)).thenReturn(Optional.empty());

        CampusDto result = dropDownService.getActiveCampusById(1);
        assertNotNull(result);
        assertNull(result.getBuildingId());
    }

    @Test
    public void testGetActiveCampusById_NotFound() {
        when(campusRepository.findActiveCampusById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> dropDownService.getActiveCampusById(1));
    }

    @Test
    public void testGetActiveGrades() {
        Grade g = new Grade();
        g.setEmpGradeId(1);
        g.setGradeName("A");
        when(gradeRepo.findByIsActive(1)).thenReturn(Arrays.asList(g));

        List<GenericDropdownDTO> result = dropDownService.getActiveGrades();
        assertEquals(1, result.size());
        assertEquals("A", result.get(0).getName());
    }

    @Test
    public void testGetActiveStructures() {
        Structure s = new Structure();
        s.setEmpStructureId(1);
        s.setStructureName("Level 1");
        when(structureRepo.findByIsActive(1)).thenReturn(Arrays.asList(s));

        List<GenericDropdownDTO> result = dropDownService.getActiveStructures();
        assertEquals(1, result.size());
        assertEquals("Level 1", result.get(0).getName());
    }

    @Test
    public void testGetCostCenters() {
        CostCenter cc = new CostCenter();
        cc.setCostCenterId(1);
        cc.setCostCenterName("CC1");
        when(costCenterRepo.findAll()).thenReturn(Arrays.asList(cc));

        List<GenericDropdownDTO> result = dropDownService.getCostCenters();
        assertEquals(1, result.size());
        assertEquals("CC1", result.get(0).getName());
    }

    @Test
    public void testGetOrganizationsWithPayrollDetails() {
        Organization o = new Organization();
        o.setOrganizationId(1);
        o.setOrganizationName("Org1");
        when(organizationRepo.findByIsActiveAndPayrollCodeIsNotNullAndPayrollMaxNoIsNotNull(1)).thenReturn(Arrays.asList(o));

        List<OrganizationDTO> result = dropDownService.getOrganizationsWithPayrollDetails();
        assertEquals(1, result.size());
        assertEquals("Org1", result.get(0).getName());
    }

    @Test
    public void testGetOrganizationsByCampusId() {
        List<GenericDropdownDTO> list = Arrays.asList(new GenericDropdownDTO(1, "Org1"));
        when(cmpsOrgRepository.findOrganizationsByCampusId(1)).thenReturn(list);

        List<GenericDropdownDTO> result = dropDownService.getOrganizationsByCampusId(1);
        assertEquals(1, result.size());
    }

    @Test
    public void testGetBuildingsByCampusId() {
        List<com.employee.dto.BuildingDropdownDTO> list = new ArrayList<>();
        when(buildingRepository.findBuildingsByCampusId(1)).thenReturn(list);

        List<com.employee.dto.BuildingDropdownDTO> result = dropDownService.getBuildingsByCampusId(1);
        assertNotNull(result);
    }

    @Test
    public void testGetAllActiveStreams() {
        List<GenericDropdownDTO> list = Arrays.asList(new GenericDropdownDTO(1, "Stream1"));
        when(streamRepository.findAllActiveStreams()).thenReturn(list);

        List<GenericDropdownDTO> result = dropDownService.getAllActiveStreams();
        assertEquals(1, result.size());
    }

    @Test
    public void testGetAllActiveEmpLevels() {
        List<GenericDropdownDTO> list = Arrays.asList(new GenericDropdownDTO(1, "Level1"));
        when(empLevelRepository.findAllActiveEmpLevels()).thenReturn(list);

        List<GenericDropdownDTO> result = dropDownService.getAllActiveEmpLevels();
        assertEquals(1, result.size());
    }

    @Test
    public void testGetAllActiveBanks() {
        OrgBank bank = new OrgBank();
        bank.setOrg_bank_id(1);
        bank.setBank_name("HDFC");
        when(orgBankRepository.findByIsActive(1)).thenReturn(Arrays.asList(bank));

        List<GenericDropdownDTO> result = dropDownService.getAllActiveBanks();
        assertEquals(1, result.size());
        assertEquals("HDFC", result.get(0).getName());
    }

    @Test
    public void testGetAllActiveBankBranches() {
        OrgBankBranch branch = new OrgBankBranch();
        branch.setOrg_bank_branch_id(1);
        branch.setBranch_name("Branch1");
        when(orgBankBranchRepository.findByIsActive(1)).thenReturn(Arrays.asList(branch));

        List<GenericDropdownDTO> result = dropDownService.getAllActiveBankBranches();
        assertEquals(1, result.size());
        assertEquals("Branch1", result.get(0).getName());
    }

    @Test
    public void testGetActiveBankBranchesByBankId() {
        OrgBankBranch branch = new OrgBankBranch();
        branch.setOrg_bank_branch_id(1);
        branch.setBranch_name("Branch1");
        when(orgBankBranchRepository.findActiveBranchesByBankId(1)).thenReturn(Arrays.asList(branch));

        List<GenericDropdownDTO> result = dropDownService.getActiveBankBranchesByBankId(1);
        assertEquals(1, result.size());
        assertEquals("Branch1", result.get(0).getName());
    }

    @Test
    public void testGetActiveChecklistDetails() {
        Object[] row = new Object[] { 1, "Checklist1" };
        when(empAppCheckListDetlRepository.findByIsActiveNative(1)).thenReturn(Collections.singletonList(row));

        List<GenericDropdownDTO> result = dropDownService.getActiveChecklistDetails();
        assertEquals(1, result.size());
        assertEquals("Checklist1", result.get(0).getName());
    }

    @Test
    public void testGetActiveDocumentTypes() {
        EmpDocType doc = new EmpDocType();
        doc.setDoc_type_id(1);
        doc.setDoc_name("Doc1");
        when(empDocTypeRepository.findByIsActive(1)).thenReturn(Arrays.asList(doc));

        List<GenericDropdownDTO> result = dropDownService.getActiveDocumentTypes();
        assertEquals(1, result.size());
        assertEquals("Doc1", result.get(0).getName());
    }

    @Test
    public void testGetActiveEmployees() {
        Employee e = new Employee();
        e.setEmp_id(1);
        e.setFirst_name("John");
        e.setLast_name("Doe");
        when(employeeRepository.findByIsActive(1)).thenReturn(Arrays.asList(e));

        List<GenericDropdownDTO> result = dropDownService.getActiveEmployees();
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
    }

    @Test
    public void testGetInactiveEmployees() {
        Employee e = new Employee();
        e.setEmp_id(2);
        e.setFirst_name("Jane");
        e.setLast_name("Doe");
        when(employeeRepository.findByIsActive(0)).thenReturn(Arrays.asList(e));

        List<GenericDropdownDTO> result = dropDownService.getInactiveEmployees();
        assertEquals(1, result.size());
        assertEquals("Jane Doe", result.get(0).getName());
    }

    @Test
    public void testGetActiveContactsByCampusId() {
        CampusContactDTO dto = new CampusContactDTO();
        when(campusContactRepository.findActiveContactsByCampusId(1)).thenReturn(Arrays.asList(dto));

        List<CampusContactDTO> result = dropDownService.getActiveContactsByCampusId(1);
        assertEquals(1, result.size());
    }

    @Test
    public void testGetAllEmployees() {
        Employee e = new Employee();
        e.setEmp_id(1);
        e.setFirst_name("John");
        e.setLast_name("Doe");
        when(employeeRepository.findByIsActive(1)).thenReturn(Arrays.asList(e));

        List<GenericDropdownDTO> result = dropDownService.getAllEmployees();
        assertEquals(1, result.size());
    }

    @Test
    public void testGetAllOrganizations() {
        Organization o = new Organization();
        o.setOrganizationId(1);
        o.setOrganizationName("Org1");
        when(organizationRepo.findAll()).thenReturn(Arrays.asList(o));

        List<GenericDropdownDTO> result = dropDownService.getAllOrganizations();
        assertEquals(1, result.size());
    }

    @Test
    public void testGetActiveCategories() {
        Category c = new Category();
        c.setCategory_id(1);
        c.setCategory_name("Cat1");
        when(categoryRepository.findByIsActive(1)).thenReturn(Arrays.asList(c));

        List<GenericDropdownDTO> result = dropDownService.getActiveCategories();
        assertEquals(1, result.size());
    }

    @Test
    public void testGetActiveCampuses_NullCategory() {
        Campus c = new Campus();
        c.setCampusId(1);
        c.setCampusName("Campus1");
        when(campusRepository.findByIsActive(1)).thenReturn(Arrays.asList(c));

        List<GenericDropdownDTO> result = dropDownService.getActiveCampuses(null);
        assertEquals(1, result.size());
    }

    @Test
    public void testGetActiveCampuses_EmptyCategory() {
        Campus c = new Campus();
        c.setCampusId(1);
        c.setCampusName("Campus1");
        when(campusRepository.findByIsActive(1)).thenReturn(Arrays.asList(c));

        List<GenericDropdownDTO> result = dropDownService.getActiveCampuses(" ");
        assertEquals(1, result.size());
    }

    @Test
    public void testGetActiveCampuses_WithBusinessType() {
        com.employee.entity.BusinessType bt = new com.employee.entity.BusinessType();
        bt.setBusinessTypeId(10);
        when(businessTypeRepository.findByBusinessTypeNameIgnoreCase("Category1")).thenReturn(Optional.of(bt));
        
        GenericDropdownDTO dto = new GenericDropdownDTO(1, "Campus1");
        when(campusRepository.findByIsActiveAndBusinessId(1, 10)).thenReturn(Arrays.asList(dto));

        List<GenericDropdownDTO> result = dropDownService.getActiveCampuses("Category1");
        assertEquals(1, result.size());
    }

    @Test
    public void testGetActiveCampuses_WithCampusNameFallback() {
        when(businessTypeRepository.findByBusinessTypeNameIgnoreCase("Campus1")).thenReturn(Optional.empty());
        
        GenericDropdownDTO dto = new GenericDropdownDTO(1, "Campus1");
        when(campusRepository.findByIsActiveAndBusinessName(1, "Campus1")).thenReturn(Arrays.asList(dto));

        List<GenericDropdownDTO> result = dropDownService.getActiveCampuses("Campus1");
        assertEquals(1, result.size());
    }

    @Test
    public void testGetCitiesByDistrictId() {
        City c = new City();
        c.setCityId(1);
        c.setCityName("City1");
        when(cityRepository.findByDistrictId(1)).thenReturn(Arrays.asList(c));

        List<GenericDropdownDTO> result = dropDownService.getCitiesByDistrictId(1);
        assertEquals(1, result.size());
    }

    @Test
    public void testGetActiveOccupations() {
        Occupation o = new Occupation();
        o.setOccupation_id(1);
        o.setOccupation_name("Occ1");
        when(occupationRepository.findByIsActive(1)).thenReturn(Arrays.asList(o));

        List<GenericDropdownDTO> result = dropDownService.getActiveOccupations();
        assertEquals(1, result.size());
    }

    @Test
    public void testGetActiveOrientations() {
        Orientation o = new Orientation();
        o.setOrientationId(1);
        o.setOrientationName("Ori1");
        when(orientationRepository.findByIsActive(1)).thenReturn(Arrays.asList(o));

        List<GenericDropdownDTO> result = dropDownService.getActiveOrientations();
        assertEquals(1, result.size());
    }

    @Test
    public void testGetBuildingDataBasedOnMainBuilding_Success() {
        Building b = new Building();
        b.setIsMainBuilding(1);
        when(buildingRepository.findbyBuildingIdAndCampusId(1, 1)).thenReturn(b);

        CampusContact cc = new CampusContact();
        cc.setDesignation("MANAGER");
        cc.setEmpName("John");
        when(campusContactRepository.findByCmpsIds(1)).thenReturn(Arrays.asList(cc));

        List<Dgmdto> result = dropDownService.getBuildingDataBasedOnMainBuilding(1, 1);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("MANAGER", result.get(0).getDegination());
    }

    @Test
    public void testGetBuildingDataBasedOnMainBuilding_NotMain() {
        Building b = new Building();
        b.setIsMainBuilding(0);
        when(buildingRepository.findbyBuildingIdAndCampusId(1, 1)).thenReturn(b);

        List<Dgmdto> result = dropDownService.getBuildingDataBasedOnMainBuilding(1, 1);
        assertNull(result);
    }

    @Test
    public void testGetBuildingDataBasedOnMainBuilding_BuildingNotFound() {
        when(buildingRepository.findbyBuildingIdAndCampusId(1, 1)).thenReturn(null);

        List<Dgmdto> result = dropDownService.getBuildingDataBasedOnMainBuilding(1, 1);
        assertNull(result);
    }

    @Test
    public void testGetBuildingDataBasedOnMainBuilding_NoContacts() {
        Building b = new Building();
        b.setIsMainBuilding(1);
        when(buildingRepository.findbyBuildingIdAndCampusId(1, 1)).thenReturn(b);
        when(campusContactRepository.findByCmpsIds(1)).thenReturn(null);

        List<Dgmdto> result = dropDownService.getBuildingDataBasedOnMainBuilding(1, 1);
        assertNull(result);
    }

    @Test
    public void testGetBuildingDataBasedOnMainBuilding_PrincipalDesignation() {
        Building b = new Building();
        b.setIsMainBuilding(1);
        when(buildingRepository.findbyBuildingIdAndCampusId(1, 1)).thenReturn(b);

        CampusContact cc = new CampusContact();
        cc.setDesignation("PRINCIPAL");
        cc.setEmpName("John");
        when(campusContactRepository.findByCmpsIds(1)).thenReturn(Arrays.asList(cc));

        List<Dgmdto> result = dropDownService.getBuildingDataBasedOnMainBuilding(1, 1);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertNull(result.get(0).getDegination());
    }

    @Test
    public void testGetBuildingDataBasedOnMainBuilding_EmptyContacts() {
        Building b = new Building();
        b.setIsMainBuilding(1);
        when(buildingRepository.findbyBuildingIdAndCampusId(1, 1)).thenReturn(b);
        when(campusContactRepository.findByCmpsIds(1)).thenReturn(new ArrayList<>());

        List<Dgmdto> result = dropDownService.getBuildingDataBasedOnMainBuilding(1, 1);
        assertNull(result);
    }

    @Test
    public void testGetCampusesByCity() {
        Campus c = new Campus();
        c.setCampusId(1);
        c.setCampusName("Campus1");
        when(campusRepository.findCampusesByCityId(1)).thenReturn(Arrays.asList(c));

        List<GenericDropdownDTO> result = dropDownService.getCampusesByCity(1);
        assertEquals(1, result.size());
    }

    @Test
    public void testGetActiveOrientationsByCampus() {
        CmpsOrientationsDTO proj = mock(CmpsOrientationsDTO.class);
        when(proj.getCmpsOrientationId()).thenReturn(1);
        when(proj.getOrientationId()).thenReturn(10);
        when(proj.getOrientationName()).thenReturn("Ori1");
        when(cmpsorientationRepository.findActiveByCmpsId(1)).thenReturn(Arrays.asList(proj));

        List<CmpsOrientationsDTO> result = dropDownService.getActiveOrientationsByCampus(1);
        assertEquals(1, result.size());
        assertEquals("Ori1", result.get(0).getOrientationName());
    }

    @Test
    public void testGetAllGroups() {
        OrientationGroup g = new OrientationGroup();
        g.setGroupId(1);
        g.setGroupName("Group1");
        when(orientationGroupRepository.findByIsActive(1)).thenReturn(Arrays.asList(g));

        List<GenericDropdownDTO> result = dropDownService.getAllGroups();
        assertEquals(1, result.size());
    }

    @Test
    public void testGetAllEmployeesByCampusId() {
        Employee e = new Employee();
        e.setEmp_id(1);
        e.setFirst_name("John");
        e.setLast_name("Doe");
        when(employeeRepository.findAllEmployeesByCampusId(1)).thenReturn(Arrays.asList(e));

        List<GenericDropdownDTO> result = dropDownService.getAllEmployeesByCampusId(1);
        assertEquals(1, result.size());
    }

    @Test
    public void testGetActiveEmployeesWithPayrollByCampusId() {
        Employee e = new Employee();
        e.setEmp_id(1);
        e.setFirst_name("John");
        e.setLast_name("Doe");
        when(employeeRepository.findActiveEmployeesWithPayrollByCampusId(1)).thenReturn(Arrays.asList(e));

        List<GenericDropdownDTO> result = dropDownService.getActiveEmployeesWithPayrollByCampusId(1);
        assertEquals(1, result.size());
    }
    @Test
    public void testGetActiveRoles() {
        com.employee.entity.Role role = new com.employee.entity.Role();
        role.setRoleId(1);
        role.setRoleName("Admin");
        when(roleRepository.findByIsActive(1)).thenReturn(Arrays.asList(role));

        List<GenericDropdownDTO> result = dropDownService.getActiveRoles();
        assertEquals(1, result.size());
        assertEquals("Admin", result.get(0).getName());
    }

    @Test
    public void testGetDesignationsByEmployeeType() {
        Designation d = new Designation();
        d.setDesignation_id(1);
        d.setDesignation_name("Dev");
        when(designationRepo.findDesignationsByEmpType(1)).thenReturn(Arrays.asList(d));

        List<GenericDropdownDTO> result = dropDownService.getDesignationsByEmployeeType(1);
        assertEquals(1, result.size());
        assertEquals("Dev", result.get(0).getName());
    }

    @Test
    public void testGetDepartments_NullEmpTypeId() {
        Department d = new Department();
        d.setDepartment_id(1);
        d.setDepartment_name("HR");
        when(departmentRepo.findByIsActive(1)).thenReturn(Arrays.asList(d));

        List<GenericDropdownDTO> result = dropDownService.getDepartments(null);
        assertEquals(1, result.size());
        assertEquals("HR", result.get(0).getName());
    }
    @Test
    public void testGetBuildingDataBasedOnMainBuilding_ContactDesignationNull() {
        Building b = new Building();
        b.setIsMainBuilding(1);
        when(buildingRepository.findbyBuildingIdAndCampusId(1, 1)).thenReturn(b);

        CampusContact cc = new CampusContact();
        cc.setDesignation(null);
        cc.setEmpName("John");
        when(campusContactRepository.findByCmpsIds(1)).thenReturn(Arrays.asList(cc));

        List<Dgmdto> result = dropDownService.getBuildingDataBasedOnMainBuilding(1, 1);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertNull(result.get(0).getDegination());
    }
}
