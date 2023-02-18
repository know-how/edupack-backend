package com.edupack.hr.context.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hr.context.models.HumanResourceDepartment;
import com.edupack.hr.context.repositories.HumanResourceDepartmentRepository;
import com.edupack.hr.context.services.Create.CreateDepartment;
import com.edupack.hr.context.services.HumanResourceDepartmentService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.services.serviceImpl
 * @Date 14/11/2022
 */
@Slf4j
@Service
public class HumanResourceDepartmentServiceImpl extends DomainServiceImpl<HumanResourceDepartment,CreateDepartment,CreateDepartment> implements HumanResourceDepartmentService {
    private final HumanResourceDepartmentRepository humanResourceDepartmentRepository;

    public HumanResourceDepartmentServiceImpl(HumanResourceDepartmentRepository humanResourceDepartmentRepository) {
        super(humanResourceDepartmentRepository);
        this.humanResourceDepartmentRepository = humanResourceDepartmentRepository;
    }

    @Override
    public HumanResourceDepartment create(CreateDepartment createDepartment) {
        try {
//            validate(createDepartment);
            if(humanResourceDepartmentRepository.existsByName(createDepartment.getName()) || humanResourceDepartmentRepository.existsByCode(createDepartment.getCode())){
                throw new InvalidRequestException("Department already exits");
            }
            val department = HumanResourceDepartment.fromCommand(createDepartment);
            return humanResourceDepartmentRepository.save(department);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    public HumanResourceDepartment update(CreateDepartment updateDepartment) {
        try {
//            validate(updateDepartment);
            if(humanResourceDepartmentRepository.existsByCodeAndIdIsNot(updateDepartment.getCode(), updateDepartment.getId())){
                throw new InvalidRequestException("Department already exits");
            }
            val department = findById(updateDepartment.getId());
            department.update(updateDepartment);
            return humanResourceDepartmentRepository.save(department);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }

    }

    @Override
    protected Class<HumanResourceDepartment> getEntityClass() {
        return null;
    }
    /* Created by knowhow on 14/11/2022 */
}
