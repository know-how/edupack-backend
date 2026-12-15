package com.edupack.Hr.context.services.serviceImpl;

import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.Hr.context.Models.HumanResourceSubDepartment;
import com.edupack.Hr.context.Repositories.HumanResourceSubDepartmentRepository;
import com.edupack.Hr.context.services.commands.SubDepartmentCommand;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.Hr.context.services.HumanResourceDepartmentService;
import com.edupack.Hr.context.services.HumanResourceSubDepartmentService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services
 * @Date 5/11/2022
 */
@Service
@Slf4j
public class HumanResourceSubDepartmentServiceImpl extends DomainServiceImpl<HumanResourceSubDepartment, SubDepartmentCommand, SubDepartmentCommand> implements HumanResourceSubDepartmentService {
    /* Created by knowhow on 5/11/2022 */

    HumanResourceSubDepartmentRepository humanResourceSubDepartmentRepository;
    HumanResourceDepartmentService humanResourceDepartmentService;

    public HumanResourceSubDepartmentServiceImpl(HumanResourceSubDepartmentRepository humanResourceSubDepartmentRepository,
                                                 HumanResourceDepartmentService humanResourceDepartmentService){
        super(humanResourceSubDepartmentRepository);
        this.humanResourceSubDepartmentRepository = humanResourceSubDepartmentRepository;
        this.humanResourceDepartmentService = humanResourceDepartmentService;
    }

    @Override
    public HumanResourceSubDepartment create(SubDepartmentCommand creatSubDepartmentCommand) {
        try {
//            validate(creatSubDepartmentCommand);

            val departExists = humanResourceSubDepartmentRepository.existsByNameAndCode(creatSubDepartmentCommand.getName(),creatSubDepartmentCommand.getCode());
            val department = humanResourceDepartmentService.findById(creatSubDepartmentCommand.getDepartment());

            if (departExists) {
                throw new InvalidRequestException("Department with same name and code already exists");
            }

            val subDepartment = HumanResourceSubDepartment.fromCommand(creatSubDepartmentCommand);
            subDepartment.setDepartment(department);

            return humanResourceSubDepartmentRepository.save(subDepartment);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public HumanResourceSubDepartment update(SubDepartmentCommand subDepartmentCommand) {
        try {
            validate(subDepartmentCommand);

            val departExists = humanResourceSubDepartmentRepository.existsByNameAndIdIsNot(subDepartmentCommand.getName(), subDepartmentCommand.getId());

            if (departExists) {
                throw new InvalidRequestException("Department with same name already exists");
            }

            val subDepartment = findById(subDepartmentCommand.getId());
            subDepartment.update(subDepartmentCommand);

            return humanResourceSubDepartmentRepository.save(subDepartment);
        }catch (InvalidRequestException ex) {
            throw ex;
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<HumanResourceSubDepartment> getEntityClass() {
        return null;
    }

    @Override
    public Collection<HumanResourceSubDepartment> getSubDepartmentsByDepartment(long departmentId) {
        try{
            return humanResourceSubDepartmentRepository.findByDepartment_Id(departmentId);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new RuntimeException("Error getting record");
        }
    }
}
 