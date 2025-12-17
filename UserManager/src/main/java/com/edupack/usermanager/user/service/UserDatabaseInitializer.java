package com.edupack.usermanager.user.service;

import com.edupack.Hr.context.Models.*;
import com.edupack.Hr.context.Repositories.*;
import com.edupack.commons.enums.Gender;
import com.edupack.enums.EmploymentType;
import com.edupack.enums.MaritalStatus;
import com.edupack.enums.EmploymentStatus;
import com.edupack.enums.Title;
import com.edupack.usermanager.accesscontrol.accessRoutes.dao.ModuleRepository;
import com.edupack.usermanager.accesscontrol.accessRoutes.model.ModuleList;
import com.edupack.usermanager.accesscontrol.accessRoutes.model.SystemModule;
import com.edupack.usermanager.group.Repositories.GroupRepository;
import com.edupack.usermanager.group.Models.UserGroup;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.stream.Stream;

@Configuration
@Slf4j
public class UserDatabaseInitializer implements InitializingBean {

    private final PasswordEncoder passwordEncoder;

    private final HumanResourceDepartmentRepository humanResourceDepartmentRepository;
    private final HumanResourceSubDepartmentRepository humanResourceSubDepartmentRepository;
    private final HumanResourceEmployeeGradeRepository humanResourceEmployeeGradeRepository;
    private final HumanResourceDesignationRepository humanResourceDesignationRepository;
    private final HumanResourceSectionRepository humanResourceSectionRepository;
    private final HumanResourceEmployeeRepository humanResourceEmployeeRepository;
    private final UserRepository userDao;
    private final ModuleRepository moduleRepository;

    private final GroupRepository groupRepository;
    private final com.edupack.usermanager.role.Repositories.RoleRepository roleRepository;
    private final com.edupack.Hr.api.SectionController sectionController;

    public UserDatabaseInitializer(PasswordEncoder passwordEncoder,
            HumanResourceDepartmentRepository humanResourceDepartmentRepository,
            HumanResourceSubDepartmentRepository humanResourceSubDepartmentRepository,
            HumanResourceEmployeeGradeRepository humanResourceEmployeeGradeRepository,
            HumanResourceDesignationRepository humanResourceDesignationRepository,
            HumanResourceSectionRepository humanResourceSectionRepository,
            HumanResourceEmployeeRepository humanResourceEmployeeRepository, UserRepository userDao,
            ModuleRepository moduleRepository, GroupRepository groupRepository,
            com.edupack.usermanager.role.Repositories.RoleRepository roleRepository,
            com.edupack.Hr.api.SectionController sectionController) {
        this.passwordEncoder = passwordEncoder;
        this.humanResourceDepartmentRepository = humanResourceDepartmentRepository;
        this.humanResourceSubDepartmentRepository = humanResourceSubDepartmentRepository;
        this.humanResourceEmployeeGradeRepository = humanResourceEmployeeGradeRepository;
        this.humanResourceDesignationRepository = humanResourceDesignationRepository;
        this.humanResourceSectionRepository = humanResourceSectionRepository;
        this.humanResourceEmployeeRepository = humanResourceEmployeeRepository;
        this.userDao = userDao;
        this.moduleRepository = moduleRepository;
        this.groupRepository = groupRepository;
        this.roleRepository = roleRepository;
        this.sectionController = sectionController;
    }

    @Transactional
    @Override
    public void afterPropertiesSet() throws Exception {

        Stream.of(ModuleList.values()).forEach(values -> {

            val exists = moduleRepository.existsByName(values.name());
            if (exists) {
                return;
            }
            val module = new SystemModule();
            module.setName(values.name());

            moduleRepository.save(module);
            log.debug("### Authority created : {}", values);
        });

        val optionalUser = userDao.findByUsername("admin");

        if (optionalUser.isPresent()) {
            return;
        }

        UserGroup group = groupRepository.findByName("ADMIN")
                .orElseGet(() -> {
                    UserGroup group1 = new UserGroup();
                    group1.setName("ADMIN");
                    return groupRepository.save(group1);
                });

        HumanResourceDepartment department = humanResourceDepartmentRepository.findByCode("Test01")
                .orElseGet(() -> {
                    HumanResourceDepartment department1 = new HumanResourceDepartment();
                    department1.setName("Test Department");
                    department1.setCode("Test01");
                    department1.setDescription("For testing only");
                    return humanResourceDepartmentRepository.save(department1);
                });

        HumanResourceSubDepartment subDepartment = humanResourceSubDepartmentRepository.findByCode("TestSub01")
                .orElseGet(() -> {
                    HumanResourceSubDepartment subDepartment1 = new HumanResourceSubDepartment();
                    subDepartment1.setName("Test Sub Department");
                    subDepartment1.setCode("TestSub01");
                    subDepartment1.setDepartment(department);
                    subDepartment1.setDescription("For testing only");
                    return humanResourceSubDepartmentRepository.save(subDepartment1);
                });

        HumanResourceSection section = humanResourceSectionRepository.findByCode("Section01")
                .orElseGet(() -> {
                    HumanResourceSection section1 = new HumanResourceSection();
                    section1.setName("Test Section");
                    section1.setCode("Section01");
                    section1.setSubDepartment(subDepartment);
                    section1.setDescription("For testing only");
                    return humanResourceSectionRepository.save(section1);
                });

        HumanResourceEmployeeGrade grade = humanResourceEmployeeGradeRepository.findByGrade("A1")
                .orElseGet(() -> {
                    HumanResourceEmployeeGrade grade1 = new HumanResourceEmployeeGrade();
                    grade1.setGrade("A1");
                    return humanResourceEmployeeGradeRepository.save(grade1);
                });
        //
        HumanResourceDesignation designation = humanResourceDesignationRepository.findByTitle("Software Engineer")
                .orElseGet(() -> {
                    HumanResourceDesignation designation1 = new HumanResourceDesignation();
                    designation1.setTitle("Software Engineer");
                    designation1.setDescription("For testing only software engineer");
                    designation1.setGrade(grade);
                    return humanResourceDesignationRepository.save(designation1);
                });
        //
        HumanResourceEmployee employee = humanResourceEmployeeRepository.findByEcnumber("admin")
                .orElseGet(() -> {
                    HumanResourceEmployee employee1 = new HumanResourceEmployee();
                    employee1.setFirstname("Knowledge");
                    employee1.setLastname("Kwaramba");
                    employee1.setTitle(Title.MR);
                    employee1.setEnabled(true);
                    employee1.setEmail("knowhowkwaramba@gmail.com");
                    employee1.setEcnumber("admin");
                    employee1.setDateOfBirth(LocalDate.of(1993, 12, 16));
                    employee1.setGender(Gender.MALE);
                    employee1.setAddress("1486 Houghton Park");
                    employee1.setJoiningDate(LocalDate.now());
                    employee1.setNationalId("63-1560898-L-15");
                    employee1.setNationality("Zimbabwean");
                    employee1.setPhoneNumber("0779710095");
                    employee1.setEmploymentStatus(EmploymentStatus.ACCEPTED);
                    employee1.setType(EmploymentType.PERMENANT);
                    employee1.setMaritalStatus(MaritalStatus.MARRIED);

                    val savedEmployee = humanResourceEmployeeRepository.save(employee1);
                    savedEmployee.setDepartment(department);
                    savedEmployee.setSubDepartment(subDepartment);
                    savedEmployee.setSection(section);
                    savedEmployee.setPosition(designation);

                    return humanResourceEmployeeRepository.save(savedEmployee);
                });

        val user = new User();
        user.setPassword(passwordEncoder.encode("10Mazero!"));
        user.setUsername(employee.getEcnumber());
        user.setEmail(employee.getEmail());
        user.setUserGroup(group);
        user.setEnabled(true);
        user.setSourceId(employee.getId());

        // Assign ROLE_ADMIN
        roleRepository.findByName("ROLE_ADMIN").ifPresent(user::setRole);

        userDao.save(user);

    }
}