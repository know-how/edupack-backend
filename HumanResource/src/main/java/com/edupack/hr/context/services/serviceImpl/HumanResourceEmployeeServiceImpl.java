package com.edupack.hr.context.services.serviceImpl;

import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hr.context.models.HumanResourceEmployee;
import com.edupack.hr.context.repositories.HumanResourceEmployeeRepository;
import com.edupack.hr.context.services.Create.CreateEmployeeCommand;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.hr.context.services.HumanResourceDesignationService;
import com.edupack.hr.context.services.HumanResourceEmployeeService;
import com.edupack.hr.context.services.Update.EmployeeAccountStatusChangeEvent;
import com.edupack.hr.context.services.Update.UpdateEmployeeCommand;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
public class HumanResourceEmployeeServiceImpl extends DomainServiceImpl<HumanResourceEmployee,CreateEmployeeCommand,UpdateEmployeeCommand> implements HumanResourceEmployeeService {
    /* Created by knowhow on 5/11/2022 */

    private final HumanResourceEmployeeRepository humanResourceEmployeeRepository;
    private final HumanResourceDesignationService humanResourceDesignationService;
    private final ApplicationEventPublisher applicationEventPublisher;


    public HumanResourceEmployeeServiceImpl(HumanResourceEmployeeRepository humanResourceEmployeeRepository,
                                            HumanResourceDesignationService humanResourceDesignationService,
                                            ApplicationEventPublisher applicationEventPublisher){
        super(humanResourceEmployeeRepository);
        this.humanResourceEmployeeRepository= humanResourceEmployeeRepository;
        this.humanResourceDesignationService = humanResourceDesignationService;
        this.applicationEventPublisher = applicationEventPublisher;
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
    public HumanResourceEmployee create(CreateEmployeeCommand createEmployeeCommand) {
        validate(createEmployeeCommand);

        if (humanResourceEmployeeRepository.existsByEmail(createEmployeeCommand.getEmail())) {
            throw new InvalidRequestException("User with the same email [" + createEmployeeCommand.getEmail() + "] " +
                    "already exist");
        }

//        if (userDao.existsByEmail(createUserCommand.getEmail())) {
//            throw new InvalidRequestException("User with the same email [" + createUserCommand.getEmail() + "] " +
//                    "already exist");
//        }

//        val group = groupService.findById(createUserCommand.getGroupId());

        val employee = HumanResourceEmployee.fromCommand(createEmployeeCommand);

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
    }

    @Override
    @PreAuthorize("hasAnyAuthority('DISABLE_USER', 'ENABLE_USER') or hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public HumanResourceEmployee update(UpdateEmployeeCommand updateEmployeeCommand) {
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
    public HumanResourceEmployee updateMyAccount(UpdateEmployeeCommand updateEmployeeCommand) {
        return update(updateEmployeeCommand);
    }

    @Override
    protected Class getEntityClass() {
        return null;
    }
}
 