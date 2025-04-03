package com.edupack.Payroll.context.services.serviceImpl;

import com.edupack.Hr.context.Repositories.HumanResourceEmployeeGradeRepository;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayGrade;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayGradeRepository;
import com.edupack.Payroll.context.services.HumanResourcePayrollPayGradeService;
import com.edupack.Payroll.context.services.commands.CreatePayGrade;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services.serviceImpl
 * @DATE : 01/23/2025
 */
@Service
public class HumanResourcePayrollPayGradeServiceImpl extends DomainServiceImpl<HumanResourcePayrollPayGrade, CreatePayGrade, CreatePayGrade> implements
        HumanResourcePayrollPayGradeService {
    private final HumanResourcePayrollPayGradeRepository humanResourcePayrollPayGradeRepository;
    private final HumanResourceEmployeeGradeRepository humanResourceEmployeeGradeRepository;

    public HumanResourcePayrollPayGradeServiceImpl(HumanResourcePayrollPayGradeRepository humanResourcePayrollPayGradeRepository, HumanResourcePayrollPayGradeRepository humanResourcePayrollPayGradeRepository1, HumanResourceEmployeeGradeRepository humanResourceEmployeeGradeRepository) {
        super(humanResourcePayrollPayGradeRepository);
        this.humanResourcePayrollPayGradeRepository = humanResourcePayrollPayGradeRepository1;
        this.humanResourceEmployeeGradeRepository = humanResourceEmployeeGradeRepository;
    }

    @Override
    protected Class<HumanResourcePayrollPayGrade> getEntityClass() {
        return null;
    }

    @Override
    public HumanResourcePayrollPayGrade create(CreatePayGrade createPayGrade) {
        try{
            val grade = humanResourceEmployeeGradeRepository.findById(createPayGrade.getPayGradeName())
                    .orElseThrow(() -> new InvalidRequestException("PayGrade not found"));
            if(humanResourcePayrollPayGradeRepository.existsByPayGradeName(grade)){
                throw new InvalidRequestException("PayGrade already exists");
            }
            val payGrade = HumanResourcePayrollPayGrade.fromCommand(createPayGrade);
            payGrade.setPayGradeName(grade);
            return humanResourcePayrollPayGradeRepository.save(payGrade);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourcePayrollPayGrade update(CreatePayGrade createPayGrade) {
        try{
            val grade = humanResourceEmployeeGradeRepository.findById(createPayGrade.getPayGradeName())
                    .orElseThrow(() -> new InvalidRequestException("PayGrade not found"));
            if(humanResourcePayrollPayGradeRepository.existsByPayGradeName(grade)){
                throw new InvalidRequestException("PayGrade already exists");
            }
            val payGrade = findById(createPayGrade.getId());
            payGrade.setPayGradeName(grade);
            payGrade.update(createPayGrade);
            return humanResourcePayrollPayGradeRepository.save(payGrade);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
