package com.edupack.feesmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.feesmanagement.Models.FeeType;
import com.edupack.feesmanagement.Repositories.FeeTypeRepository;
import com.edupack.feesmanagement.services.FeeTypeService;
import com.edupack.feesmanagement.services.commands.CreateFeeType;
import io.micrometer.core.instrument.config.validate.Validated;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.services.serviceImpl
 * @DATE : 04/28/2025
 */
@Service
public class FeeTypeServiceImpl extends DomainServiceImpl<FeeType, CreateFeeType,CreateFeeType> implements FeeTypeService {
    private final FeeTypeRepository feeTypeRepository;

    public FeeTypeServiceImpl(FeeTypeRepository feeTypeRepository) {
        super(feeTypeRepository);
        this.feeTypeRepository = feeTypeRepository;
    }

    @Override
    protected Class<FeeType> getEntityClass() {
        return null;
    }

    @Override
    public FeeType create(CreateFeeType createFeeType) {
        try{
            if(feeTypeRepository.existsByName(createFeeType.getName())){
                throw new InvalidRequestException("Fee type already exists");
            }
            val feeType = FeeType.fromCommand(createFeeType);
            return feeTypeRepository.save(feeType);
        }catch(Exception e){
            throw new InvalidRequestException(e.getMessage());
        }
    }

    @Override
    public FeeType update(CreateFeeType createFeeType) {
        try{
            if(feeTypeRepository.existsByNameAndIdIsNot(createFeeType.getName(), createFeeType.getId())){
                throw new InvalidRequestException("Fee type with that name already exists");
            }
            val feeType = findById(createFeeType.getId());
            feeType.update(createFeeType);
            return feeTypeRepository.save(feeType);
        }catch (Exception e){
            throw new InvalidRequestException(e.getMessage());
        }
    }
}
