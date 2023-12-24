package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Hr.context.services.HumanResourceEmployeeService;
import com.edupack.Leave.context.Models.HumanResourceLeaveAccrual;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveAccrualRepository;
import com.edupack.Leave.context.services.HumanResourceLeaveAccrualService;
import com.edupack.Leave.context.services.HumanResourceLeaveTypeService;
import com.edupack.Leave.context.services.commands.CreateLeaveAccrual;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services.serviceImpl
 * @Date 15/09/2023
 */
@Service
@Slf4j
public class HumanResourceLeaveAccrualImpl extends DomainServiceImpl<HumanResourceLeaveAccrual, CreateLeaveAccrual,CreateLeaveAccrual> implements
        HumanResourceLeaveAccrualService {

    private final HumanResourceLeaveAccrualRepository humanResourceLeaveAccrualRepository;
    private final HumanResourceEmployeeService humanResourceEmployeeService;
    private final HumanResourceLeaveTypeService humanResourceLeaveTypeService;

    public HumanResourceLeaveAccrualImpl(HumanResourceLeaveAccrualRepository humanResourceLeaveAccrualRepository, HumanResourceEmployeeRepository humanResourceEmployeeRepository, HumanResourceEmployeeService humanResourceEmployeeService, HumanResourceLeaveTypeService humanResourceLeaveTypeService) {
        super(humanResourceLeaveAccrualRepository);
        this.humanResourceLeaveAccrualRepository = humanResourceLeaveAccrualRepository;
        this.humanResourceEmployeeService = humanResourceEmployeeService;
        this.humanResourceLeaveTypeService = humanResourceLeaveTypeService;
    }

    @Override
    public HumanResourceLeaveAccrual create(CreateLeaveAccrual createLeaveAccrual) {
        try{
            val employee = humanResourceEmployeeService.findById(createLeaveAccrual.getEmployee());
            System.out.println(employee.getEmail());
//            val leaveType = humanResourceLeaveTypeService.findById(createLeaveAccrual.getLeaveType());
            if(humanResourceLeaveAccrualRepository.findByEmployee(employee).isPresent()){
               throw new InvalidRequestException("Leave accrual for employee already exist");
            }
            val leaveAccrual = HumanResourceLeaveAccrual.fromCommand(createLeaveAccrual);
            leaveAccrual.setEmployee(employee);
            return humanResourceLeaveAccrualRepository.save(leaveAccrual);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public HumanResourceLeaveAccrual update(CreateLeaveAccrual updateLeaveAccrual) {
        try{
            val employee = humanResourceEmployeeService.findById(updateLeaveAccrual.getEmployee());
            if (humanResourceLeaveAccrualRepository.existsByEmployeeAndIdIsNot(employee,updateLeaveAccrual.getId())){
                throw new InvalidRequestException("Leave accrual already exists");
            }

            val leaveAccrual = findById(updateLeaveAccrual.getId());
            leaveAccrual.setAccrualAmount(leaveAccrual.getAccrualAmount() + updateLeaveAccrual.getAccrualAmount());
            return humanResourceLeaveAccrualRepository.save(leaveAccrual);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<HumanResourceLeaveAccrual> getEntityClass() {
        return null;
    }

    @Override
    public Optional<HumanResourceLeaveAccrual> findByEmployeeId(Long employeeId) {
        return humanResourceLeaveAccrualRepository.findByEmployeeId(employeeId);
    }
}
