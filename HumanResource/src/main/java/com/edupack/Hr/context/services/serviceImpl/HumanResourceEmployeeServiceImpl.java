package com.edupack.Hr.context.services.serviceImpl;

import com.edupack.Hr.context.Models.HumanResourceEmployeeBaseSalary;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeBaseSalaryRepository;
import com.edupack.Hr.context.services.*;
import com.edupack.Hr.context.services.commands.CreateBaseSalary;
import com.edupack.Recruitment.context.services.RecruitmentApplicantDetailService;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Hr.context.services.commands.CreateEmployeeCommand;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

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
public class HumanResourceEmployeeServiceImpl extends DomainServiceImpl<HumanResourceEmployee,CreateEmployeeCommand,CreateEmployeeCommand> implements HumanResourceEmployeeService {
    /* Created by knowhow on 5/11/2022 */

    private final HumanResourceEmployeeRepository humanResourceEmployeeRepository;
    private final HumanResourceDesignationService humanResourceDesignationService;
    private final HumanResourceDepartmentService humanResourceDepartmentService;
    private final HumanResourceSubDepartmentService humanResourceSubDepartmentService;
    private final HumanResourceSectionService humanResourceSectionService;
    private final RecruitmentApplicantDetailService recruitmentApplicantDetailService;
    private final ApplicationEventPublisher applicationEventPublisher;

    private final  HumanResourceEmployeeBaseSalaryService humanResourceEmployeeBaseSalaryService;

//    private final HumanResourceEmployeeBaseSalaryRepository humanResourceEmployeeBaseSalaryRepository;

    public HumanResourceEmployeeServiceImpl(HumanResourceEmployeeRepository humanResourceEmployeeRepository,
                                            HumanResourceDesignationService humanResourceDesignationService,
                                            HumanResourceDepartmentService humanResourceDepartmentService,
                                            HumanResourceSubDepartmentService humanResourceSubDepartmentService,
                                            HumanResourceSectionService humanResourceSectionService,
                                            RecruitmentApplicantDetailService recruitmentApplicantDetailService,
                                            ApplicationEventPublisher applicationEventPublisher,
                                            HumanResourceEmployeeBaseSalaryService humanResourceEmployeeBaseSalaryService,
                                            HumanResourceEmployeeBaseSalaryRepository humanResourceEmployeeBaseSalaryRepository){
        super(humanResourceEmployeeRepository);
        this.humanResourceEmployeeRepository= humanResourceEmployeeRepository;
        this.humanResourceDesignationService = humanResourceDesignationService;
        this.humanResourceDepartmentService = humanResourceDepartmentService;
        this.humanResourceSubDepartmentService = humanResourceSubDepartmentService;
        this.humanResourceSectionService = humanResourceSectionService;
        this.recruitmentApplicantDetailService = recruitmentApplicantDetailService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.humanResourceEmployeeBaseSalaryService = humanResourceEmployeeBaseSalaryService;
//        this.humanResourceEmployeeBaseSalaryRepository = humanResourceEmployeeBaseSalaryRepository;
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
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error getting record");
        }

    }


    @Override
    @PreAuthorize("hasAnyAuthority('CREATE_USER') or hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    @Transactional
    public HumanResourceEmployee create(CreateEmployeeCommand createEmployeeCommand) {
//        validate(createEmployeeCommand);
        try{
            if (humanResourceEmployeeRepository.existsByEmail(createEmployeeCommand.getEmail())) {
                throw new InvalidRequestException("User with the same email [" + createEmployeeCommand.getEmail() + "] " +
                        "already exist");
            }
            val department = humanResourceDepartmentService.findById(createEmployeeCommand.getDepartment());
            val subDepartment = humanResourceSubDepartmentService.findById(createEmployeeCommand.getSubDepartment());
            val section = humanResourceSectionService.findById(createEmployeeCommand.getSection());
            val recruitmentDetails= recruitmentApplicantDetailService.findById(createEmployeeCommand.getApplicant());
            System.out.println(createEmployeeCommand);
//        if (userDao.existsByEmail(createUserCommand.getEmail())) {
//            throw new InvalidRequestException("User with the same email [" + createUserCommand.getEmail() + "] " +
//                    "already exist");
//        }

//        val group = groupService.findById(createUserCommand.getGroupId());

            System.out.println(createEmployeeCommand);
            val employee = HumanResourceEmployee.fromCommand(createEmployeeCommand);
            val baseSalary = humanResourceEmployeeBaseSalaryService.findById(createEmployeeCommand.getBaseSalary());

            if(department == null){
                throw new InvalidRequestException("Either given department does not exist in the system");
            }else {
                employee.setDepartment(department);
            }
            if(recruitmentDetails == null){
                throw new InvalidRequestException("Either given department does not exist in the system");
            }else {
                employee.setApplicant(recruitmentDetails);
            }

            if(baseSalary == null){
                throw new InvalidRequestException("Either given department does not exist in the system");
            }else {
                employee.setBaseSalary(baseSalary);
            }

            employee.setSubDepartment(subDepartment);
            employee.setSection(section);
//        val password = passwordGenerator.generate();
//
//        user.setPassword(passwordEncoder.encode(password));
//
//        user.setGroup(group);
//
            val persistedEmployee = humanResourceEmployeeRepository.save(employee);
//
//        val newUserEvent = new NewUserEvent( persistedUser, password);
//
//        applicationEventPublisher.publishEvent(newUserEvent);

            return persistedEmployee;
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    @PreAuthorize("hasAnyAuthority('DISABLE_USER', 'ENABLE_USER') or hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public HumanResourceEmployee update(CreateEmployeeCommand updateEmployeeCommand) {
        validate(updateEmployeeCommand);

        humanResourceEmployeeRepository.findByEmail(updateEmployeeCommand.getEmail())
                .filter(employee ->
                        !employee.getEcnumber().equals(updateEmployeeCommand.getEcnumber()) || (employee.getId() != updateEmployeeCommand.getId()))
                .ifPresent(employee -> {
                    throw new InvalidRequestException("Email is already being used by another employee");
                });

        val employee = findEmployee(updateEmployeeCommand.getId(), updateEmployeeCommand.getEcnumber(), updateEmployeeCommand.getEmail());

        employee.update(updateEmployeeCommand);

        return humanResourceEmployeeRepository.save(employee);
    }

    @PreAuthorize("hasAnyAuthority('DISABLE_USER', 'ENABLE_USER') or hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public HumanResourceEmployee changeEmployeeStatus(long employeeId, boolean status) {

        val employee = findEmployee(employeeId, null, null);

        employee.setEnabled(status);

        val updatedEmployee = humanResourceEmployeeRepository.save(employee);

//        val employeeAccountStatusChangeEvent = new EmployeeAccountStatusChangeEvent(updatedEmployee);
//
//        applicationEventPublisher.publishEvent(employeeAccountStatusChangeEvent);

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
 