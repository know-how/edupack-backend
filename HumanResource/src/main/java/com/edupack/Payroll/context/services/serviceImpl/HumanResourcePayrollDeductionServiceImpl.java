package com.edupack.Payroll.context.services.serviceImpl;

import com.edupack.Payroll.context.Models.HumanResourcePayrollDeduction;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollDeductionRepository;
import com.edupack.Payroll.context.services.HumanResourcePayrollDeductionService;
import com.edupack.Payroll.context.services.commands.CreatePayrollDeduction;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.services.serviceImpl
 * @Date 27/09/2023
 */
@Service
@Slf4j
public class HumanResourcePayrollDeductionServiceImpl extends DomainServiceImpl<HumanResourcePayrollDeduction, CreatePayrollDeduction, CreatePayrollDeduction> implements
        HumanResourcePayrollDeductionService {

    private final HumanResourcePayrollDeductionRepository humanResourcePayrollDeductionsRepository;

    public HumanResourcePayrollDeductionServiceImpl(HumanResourcePayrollDeductionRepository humanResourcePayrollDeductionRepository) {
        super(humanResourcePayrollDeductionRepository);
        this.humanResourcePayrollDeductionsRepository = humanResourcePayrollDeductionRepository;
    }

    @Override
    public HumanResourcePayrollDeduction create(CreatePayrollDeduction createPayrollDeductions) {
        try {
            if (humanResourcePayrollDeductionsRepository.existsByName(createPayrollDeductions.getName())){
                throw  new InvalidRequestException("Payroll deduction already exists");
            }
            val deduction = HumanResourcePayrollDeduction.fromCommand(createPayrollDeductions);
            return humanResourcePayrollDeductionsRepository.save(deduction);
        }catch (Exception ex){
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    public HumanResourcePayrollDeduction update(CreatePayrollDeduction createPayrollDeductions) {
        try {
            if (humanResourcePayrollDeductionsRepository.existsByNameAndIdIsNot(createPayrollDeductions.getName(), createPayrollDeductions.getId())){
                throw  new InvalidRequestException("Payroll deduction already exists");
            }
            val deduction= findById(createPayrollDeductions.getId());
            deduction.update(createPayrollDeductions);
            return humanResourcePayrollDeductionsRepository.save(deduction);
        }catch (Exception ex){
            throw new InvalidRequestException("Error updating record "+ ex);
        }
    }

    @Override
    protected Class<HumanResourcePayrollDeduction> getEntityClass() {
        return null;
    }

    @Override
    public List<HumanResourcePayrollDeduction> getDeductionsByIds(List<Long> id) {
        try{
            return humanResourcePayrollDeductionsRepository.findByIdIn(id);
        }catch (Exception ex){
            throw new InvalidRequestException("Failed to get list of deductions");
        }
    }
}
