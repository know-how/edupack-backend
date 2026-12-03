package com.edupack.Hr.context.services.serviceImpl;

import com.edupack.Hr.context.Repositories.*;
import com.edupack.Hr.context.helpers.EmployeeSpecification;
import com.edupack.Hr.context.services.*;
import com.edupack.Recruitment.context.Repositories.RecruitmentApplicantDetailRepository;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.services.commands.CreateEmployeeCommand;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static com.edupack.commons.validations.Validations.validate;
import static java.util.Objects.nonNull;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services
 * @Date 5/11/2022
 */
@Slf4j
@Transactional
@Service
public class HumanResourceEmployeeServiceImpl
        extends DomainServiceImpl<HumanResourceEmployee, CreateEmployeeCommand, CreateEmployeeCommand>
        implements HumanResourceEmployeeService {
    /* Created by knowhow on 5/11/2022 */

    private final HumanResourceEmployeeRepository humanResourceEmployeeRepository;
    private final HumanResourceDesignationRepository humanResourceDesignationRepository;
    private final HumanResourceDepartmentRepository humanResourceDepartmentRepository;
    private final HumanResourceSubDepartmentRepository humanResourceSubDepartmentRepository;
    private final HumanResourceSectionRepository humanResourceSectionRepository;
    private final RecruitmentApplicantDetailRepository recruitmentApplicantDetailRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final com.edupack.utilities.ai.AiSearchService aiSearchService;

    public HumanResourceEmployeeServiceImpl(HumanResourceEmployeeRepository humanResourceEmployeeRepository,
            HumanResourceDesignationRepository humanResourceDesignationRepository,
            HumanResourceDepartmentRepository humanResourceDepartmentRepository,
            HumanResourceSubDepartmentRepository humanResourceSubDepartmentRepository,
            HumanResourceSectionRepository humanResourceSectionRepository,
            RecruitmentApplicantDetailRepository recruitmentApplicantDetailRepository,
            ApplicationEventPublisher applicationEventPublisher,
            com.edupack.utilities.ai.AiSearchService aiSearchService) {
        super(humanResourceEmployeeRepository);
        this.humanResourceEmployeeRepository = humanResourceEmployeeRepository;
        this.humanResourceDesignationRepository = humanResourceDesignationRepository;
        this.humanResourceDepartmentRepository = humanResourceDepartmentRepository;
        this.humanResourceSubDepartmentRepository = humanResourceSubDepartmentRepository;
        this.humanResourceSectionRepository = humanResourceSectionRepository;
        this.recruitmentApplicantDetailRepository = recruitmentApplicantDetailRepository;
        this.applicationEventPublisher = applicationEventPublisher;
        this.aiSearchService = aiSearchService;
    }

    @Override
    public HumanResourceEmployee findEmployee(long employeeId, String ecnumber, String email) {

        try {
            if (nonNull(ecnumber)) {
                return humanResourceEmployeeRepository.findByEcnumber(ecnumber)
                        .orElseThrow(() -> new RecordNotFoundException("Employee record was not found"));
            }

            if (nonNull(email)) {
                return humanResourceEmployeeRepository.findByEmail(email)
                        .orElseThrow(() -> new RecordNotFoundException("Employee record was not found"));
            }

            return humanResourceEmployeeRepository.findById(employeeId)
                    .orElseThrow(() -> new RecordNotFoundException("Employee record was not found"));
        } catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error getting record");
        }

    }

    @Override
    public Page<HumanResourceEmployee> findAllDeep(Pageable pageable, String searchQuery, Map<String, String> filters) {
        // Build a single specification from the search query and the dynamic filters
        Specification<HumanResourceEmployee> spec = Specification
                .where(new EmployeeSpecification(searchQuery, filters));

        // Use the repository with the specification to get the filtered and paginated
        // results
        return humanResourceEmployeeRepository.findAll(spec, pageable);
    }

    @Override
    // @PreAuthorize("hasAnyAuthority('HR:POST:/v1/hr/create-employee') or hasAnyRole('ROLE_ADMIN',
    // 'ADMIN')")
    @Transactional
    public HumanResourceEmployee create(CreateEmployeeCommand createEmployeeCommand) {
        try {
            System.out.println(createEmployeeCommand);
            if (humanResourceEmployeeRepository.existsByEmail(createEmployeeCommand.getEmail())) {
                throw new InvalidRequestException(
                        "User with the same email [" + createEmployeeCommand.getEmail() + "] " +
                                "already exist");
            }
            val department = humanResourceDepartmentRepository.findById(createEmployeeCommand.getDepartment())
                    .orElseThrow(
                            () -> new RecordNotFoundException("Either given department does not exist in the system"));
            val designation = humanResourceDesignationRepository.findById(createEmployeeCommand.getPosition())
                    .orElseThrow(
                            () -> new RecordNotFoundException("Either given designation does not exist in the system"));
            val subDepartment = humanResourceSubDepartmentRepository.findById(createEmployeeCommand.getSubDepartment())
                    .orElseThrow(() -> new RecordNotFoundException(
                            "Either given sub department does not exist in the system"));
            val recruitmentDetails = recruitmentApplicantDetailRepository.findById(createEmployeeCommand.getApplicant())
                    .orElseThrow(
                            () -> new RecordNotFoundException("Either given applicant does not exist in the system"));

            // if (userDao.existsByEmail(createUserCommand.getEmail())) {
            // throw new InvalidRequestException("User with the same email [" +
            // createUserCommand.getEmail() + "] " +
            // "already exist");
            // }

            // val group = groupService.findById(createUserCommand.getGroupId());

            System.out.println(createEmployeeCommand);
            val employee = HumanResourceEmployee.fromCommand(createEmployeeCommand);
            employee.setDepartment(department);
            employee.setPosition(designation);
            employee.setApplicant(recruitmentDetails);
            employee.setSubDepartment(subDepartment);
            if (createEmployeeCommand.getSection() != null) {
                val section = humanResourceSectionRepository.findById(createEmployeeCommand.getSection())
                        .orElseThrow(
                                () -> new RecordNotFoundException("Either given section does not exist in the system"));
                employee.setSection(section);
            }
            // val password = passwordGenerator.generate();
            //
            // user.setPassword(passwordEncoder.encode(password));
            //
            // user.setGroup(group);
            //
            //
            // val newUserEvent = new NewUserEvent( persistedUser, password);
            //
            // applicationEventPublisher.publishEvent(newUserEvent);

            HumanResourceEmployee savedEmployee = humanResourceEmployeeRepository.save(employee);

            // Index for AI Search
            try {
                String description = "Employee: " + savedEmployee.getFirstname() + " " + savedEmployee.getLastname() +
                        ", EC Number: " + savedEmployee.getEcnumber() +
                        ", Email: " + savedEmployee.getEmail();
                if (savedEmployee.getPosition() != null) {
                    description += ", Position: " + savedEmployee.getPosition().getTitle(); // Designation has
                                                                                            // getTitle()
                                                                                            // getName()
                }
                aiSearchService.indexEntity(savedEmployee.getId().toString(), description);
            } catch (Exception e) {
                log.error("Failed to index employee for AI search", e);
            }

            return savedEmployee;
        } catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException(ex.getMessage());
        }
    }

    @Override
    @PreAuthorize("hasAnyAuthority('HR:PUT:/v1/hr/update/{employeeId}') or hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    @Transactional
    public HumanResourceEmployee update(CreateEmployeeCommand updateEmployeeCommand) {
        validate(updateEmployeeCommand);

        humanResourceEmployeeRepository.findByEmail(updateEmployeeCommand.getEmail())
                .filter(employee -> !employee.getEcnumber().equals(updateEmployeeCommand.getEcnumber())
                        || (employee.getId() != updateEmployeeCommand.getId()))
                .ifPresent(employee -> {
                    throw new InvalidRequestException("Email is already being used by another employee");
                });

        val employee = findEmployee(updateEmployeeCommand.getId(), updateEmployeeCommand.getEcnumber(),
                updateEmployeeCommand.getEmail());

        employee.update(updateEmployeeCommand);

        return humanResourceEmployeeRepository.save(employee);
    }

    @PreAuthorize("hasAnyAuthority('HR:PATCH:/v1/hr/employee/{employeeId}') or hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public HumanResourceEmployee changeEmployeeStatus(long employeeId, boolean status) {

        val employee = findEmployee(employeeId, null, null);

        employee.setEnabled(status);

        val updatedEmployee = humanResourceEmployeeRepository.save(employee);

        // val employeeAccountStatusChangeEvent = new
        // EmployeeAccountStatusChangeEvent(updatedEmployee);
        //
        // applicationEventPublisher.publishEvent(employeeAccountStatusChangeEvent);

        return updatedEmployee;

    }

    @PreAuthorize("#updateEmployeeCommand.employee_number == authentication.principal.employee_number")
    public HumanResourceEmployee updateMyAccount(CreateEmployeeCommand updateEmployeeCommand) {
        return update(updateEmployeeCommand);
    }

    @Override
    protected Class<HumanResourceEmployee> getEntityClass() {
        return HumanResourceEmployee.class;
    }
}
