package com.edupack.Hr.context.services.serviceImpl;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Models.HumanResourceEmployeeBaseSalary;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeBaseSalaryRepository;
import com.edupack.Hr.context.services.HumanResourceEmployeeBaseSalaryService;
import com.edupack.Hr.context.services.HumanResourceEmployeeService;
import com.edupack.Hr.context.services.commands.CreateBaseSalary;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Hr.context.services.serviceImpl
 * @Date 25/09/2023
 */
@Service
@Slf4j
public class HumanResourceEmployeeBaseSalaryServiceImpl extends DomainServiceImpl<HumanResourceEmployeeBaseSalary, CreateBaseSalary,CreateBaseSalary> implements
        HumanResourceEmployeeBaseSalaryService {
    private final HumanResourceEmployeeBaseSalaryRepository humanResourceEmployeeBaseSalaryRepository;
    private final HumanResourceEmployeeService humanResourceEmployeeService;

    public HumanResourceEmployeeBaseSalaryServiceImpl(HumanResourceEmployeeBaseSalaryRepository humanResourceEmployeeBaseSalaryRepository, HumanResourceEmployeeService humanResourceEmployeeService) {
        super(humanResourceEmployeeBaseSalaryRepository);
        this.humanResourceEmployeeBaseSalaryRepository = humanResourceEmployeeBaseSalaryRepository;
        this.humanResourceEmployeeService = humanResourceEmployeeService;
    }

    @Override
    public HumanResourceEmployeeBaseSalary create(CreateBaseSalary createBaseSalary) {
        try{
            val employee = humanResourceEmployeeService.findById(createBaseSalary.getId());
            if (humanResourceEmployeeBaseSalaryRepository.findByEmployee(employee).isPresent()){
                throw new InvalidRequestException("Employee salary already added");
            }
            val salary = HumanResourceEmployeeBaseSalary.fromCommand(createBaseSalary);
            salary.setEmployee(employee);
            return humanResourceEmployeeBaseSalaryRepository.save(salary);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public HumanResourceEmployeeBaseSalary update(CreateBaseSalary createBaseSalary) {
        try{
            val salary = findById(createBaseSalary.getId());
            salary.update(createBaseSalary);
            return humanResourceEmployeeBaseSalaryRepository.save(salary);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<HumanResourceEmployeeBaseSalary> getEntityClass() {
        return null;
    }
}
