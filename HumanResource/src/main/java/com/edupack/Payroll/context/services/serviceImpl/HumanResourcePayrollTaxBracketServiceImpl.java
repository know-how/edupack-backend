package com.edupack.Payroll.context.services.serviceImpl;

import com.edupack.Payroll.context.Models.HumanResourcePayrollTaxBracket;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollTaxBracketRepository;
import com.edupack.Payroll.context.services.HumanResourcePayrollTaxBracketService;
import com.edupack.Payroll.context.services.commands.CreateTaxBracket;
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
public class HumanResourcePayrollTaxBracketServiceImpl extends DomainServiceImpl<HumanResourcePayrollTaxBracket, CreateTaxBracket,CreateTaxBracket> implements
        HumanResourcePayrollTaxBracketService {
    private final HumanResourcePayrollTaxBracketRepository humanResourcePayrollTaxBracketRepository;

    public HumanResourcePayrollTaxBracketServiceImpl(HumanResourcePayrollTaxBracketRepository humanResourcePayrollTaxBracketRepository) {
        super(humanResourcePayrollTaxBracketRepository);
        this.humanResourcePayrollTaxBracketRepository = humanResourcePayrollTaxBracketRepository;
    }

    @Override
    protected Class<HumanResourcePayrollTaxBracket> getEntityClass() {
        return null;
    }

    @Override
    public HumanResourcePayrollTaxBracket create(CreateTaxBracket createTaxBracket) {
        try{
            if(humanResourcePayrollTaxBracketRepository.existsByTaxType(createTaxBracket.getTaxType())){
                throw new InvalidRequestException("Tax type already exists");
            }
            val taxType = HumanResourcePayrollTaxBracket.fromCommand(createTaxBracket);
            return humanResourcePayrollTaxBracketRepository.save(taxType);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourcePayrollTaxBracket update(CreateTaxBracket createTaxBracket) {
        try{
            if(humanResourcePayrollTaxBracketRepository.existsByTaxTypeAndIdIsNot(createTaxBracket.getTaxType(), createTaxBracket.getId())){
                throw new InvalidRequestException("Tax type already exists");
            }
            val taxType = findById(createTaxBracket.getId());
            taxType.update(createTaxBracket);
            return humanResourcePayrollTaxBracketRepository.save(taxType);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
