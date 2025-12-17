package com.edupack.Hr.context.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Models.HumanResourceEmployeeDependant;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeDependantRepository;
import com.edupack.Hr.context.services.commands.CreateEmployeeDependant;
import com.edupack.Hr.context.services.HumanResourceEmployeeDependantService;
import com.edupack.Hr.context.services.HumanResourceEmployeeService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.Collection;

import static com.edupack.commons.validations.Validations.validate;


/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.com.edupack.projects.services.serviceImpl
 * @Date 15/11/2022
 */
@Slf4j
@Service
public class HumanResourceEmployeeDependantServiceImpl extends DomainServiceImpl<HumanResourceEmployeeDependant, CreateEmployeeDependant, CreateEmployeeDependant>
implements HumanResourceEmployeeDependantService {
    /* Created by knowhow on 15/11/2022 */

    private final HumanResourceEmployeeDependantRepository humanResourceEmployeeDependantRepository;
    private final HumanResourceEmployeeService humanResourceEmployeeService;

    public HumanResourceEmployeeDependantServiceImpl(HumanResourceEmployeeDependantRepository humanResourceEmployeeDependantRepository, HumanResourceEmployeeService humanResourceEmployeeService) {
        super(humanResourceEmployeeDependantRepository);
        this.humanResourceEmployeeDependantRepository = humanResourceEmployeeDependantRepository;
        this.humanResourceEmployeeService = humanResourceEmployeeService;
    }

    @Override
    public HumanResourceEmployeeDependant create(CreateEmployeeDependant createEmployeeDependant) {
        try {
            validate(createEmployeeDependant);
            val employee = humanResourceEmployeeService.findById(createEmployeeDependant.getEmployee());
            if(humanResourceEmployeeDependantRepository.existsByFullnameAndNationalId(createEmployeeDependant.getFullname(), createEmployeeDependant.getNationalId())){
                throw new InvalidRequestException("Employee dependant details already exists");
            }
            val dependant = HumanResourceEmployeeDependant.fromCommand(createEmployeeDependant);
            dependant.setEmployee(employee);
            return humanResourceEmployeeDependantRepository.save(dependant);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public HumanResourceEmployeeDependant update(CreateEmployeeDependant updateEmployeeDependant) {
        try {
            validate(updateEmployeeDependant);
            if(humanResourceEmployeeDependantRepository.existsByFullnameAndIdIsNot(updateEmployeeDependant.getFullname(), updateEmployeeDependant.getId())){
                throw new InvalidRequestException("Employee dependant already exists");
            }
            val dependant = findById(updateEmployeeDependant.getId());
            dependant.update(updateEmployeeDependant);
            return humanResourceEmployeeDependantRepository.save(dependant);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<HumanResourceEmployeeDependant> getEntityClass() {
        return null;
    }

    @Override
    public Collection<HumanResourceEmployeeDependant> findEmployeeDependencies(HumanResourceEmployee employee){
        return humanResourceEmployeeDependantRepository.findByEmployee(employee);
//                .orElseThrow(()->new RecordNotFoundException("No dependants found"));
    }
}
 