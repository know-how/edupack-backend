package com.edupack.Payroll.context.services.serviceImpl;

import com.edupack.Payroll.context.Models.HumanResourcePayrollEarning;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollEarningRepository;
import com.edupack.Payroll.context.services.HumanResourcePayrollEarningService;
import com.edupack.Payroll.context.services.commands.CreatePayrollEarning;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.services.serviceImpl
 * @Date 25/09/2023
 */
@Service
public class HumanResourcePayrollEarningServiceImpl extends DomainServiceImpl<HumanResourcePayrollEarning, CreatePayrollEarning, CreatePayrollEarning> implements
        HumanResourcePayrollEarningService {

    private final HumanResourcePayrollEarningRepository humanResourcePayrollEarningRepository;

    public HumanResourcePayrollEarningServiceImpl(HumanResourcePayrollEarningRepository humanResourcePayrollEarningRepository) {
        super(humanResourcePayrollEarningRepository);
        this.humanResourcePayrollEarningRepository = humanResourcePayrollEarningRepository;
    }

    @Override
    public HumanResourcePayrollEarning create(CreatePayrollEarning createPayrollEarnings) {
        try {
            if (humanResourcePayrollEarningRepository.existsByName(createPayrollEarnings.getName())){
                throw  new InvalidRequestException("Payroll earnings already exists");
            }
            val earning = HumanResourcePayrollEarning.fromCommand(createPayrollEarnings);
            return humanResourcePayrollEarningRepository.save(earning);
        }catch (Exception ex){
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    public HumanResourcePayrollEarning update(CreatePayrollEarning createPayrollEarnings) {
        try {
            if (humanResourcePayrollEarningRepository.existsByNameAndIdIsNot(createPayrollEarnings.getName(), createPayrollEarnings.getId())){
                throw  new InvalidRequestException("Payroll earning already exists");
            }
            val earning = findById(createPayrollEarnings.getId());
            earning.update(createPayrollEarnings);
            return humanResourcePayrollEarningRepository.save(earning);
        }catch (Exception ex){
            throw new InvalidRequestException("Error updating record "+ ex);
        }
    }

    @Override
    protected Class<HumanResourcePayrollEarning> getEntityClass() {
        return null;
    }

    @Override
    public List<HumanResourcePayrollEarning> getEarningsByIds(List<Long> id) {
        try{
            return humanResourcePayrollEarningRepository.findByIdIn(id);
        }catch (Exception ex){
            throw new InvalidRequestException("Failed to get list of earnings");
        }
    }
}
