package com.edupack.feesmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainService;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.feesmanagement.Models.FeeComponent;
import com.edupack.feesmanagement.Repositories.FeeComponentRepository;
import com.edupack.feesmanagement.services.FeeComponentService;
import com.edupack.feesmanagement.services.commands.CreateFeeComponent;
import com.edupack.feesmanagement.services.commands.CreateFeeType;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.services.serviceImpl
 * @DATE : 04/28/2025
 */
@Service
public class FeeComponentServiceImpl extends DomainServiceImpl<FeeComponent, CreateFeeComponent, CreateFeeComponent> implements FeeComponentService {
    public final FeeComponentRepository feeComponentRepository;

    public FeeComponentServiceImpl(FeeComponentRepository feeComponentRepository) {
        super(feeComponentRepository);
        this.feeComponentRepository = feeComponentRepository;
    }

    @Override
    protected Class<FeeComponent> getEntityClass() {
        return null;
    }

    @Override
    public FeeComponent create(CreateFeeComponent createFeeComponent) {
        try {
            return null;
        }catch (Exception e){
            throw new InvalidRequestException(e.getMessage());
        }
    }

    @Override
    public FeeComponent update(CreateFeeComponent createFeeComponent) {
        return null;
    }
}
