package com.edupack.feesmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.feesmanagement.Models.FeeItem;
import com.edupack.feesmanagement.Repositories.FeeItemRepository;
import com.edupack.feesmanagement.services.FeeItemService;
import com.edupack.feesmanagement.services.commands.CreateFeeItem;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.services.serviceImpl
 * @DATE : 06/24/2025
 */
@Service
public class FeeItemServiceImpl extends DomainServiceImpl<FeeItem, CreateFeeItem, CreateFeeItem>
        implements FeeItemService {
    private final FeeItemRepository feeItemRepository;
    public FeeItemServiceImpl(FeeItemRepository feeItemRepository) {
        super(feeItemRepository);
        this.feeItemRepository = feeItemRepository;
    }


    @Override
    protected Class<FeeItem> getEntityClass() {
        return null;
    }

    @Override
    public FeeItem create(CreateFeeItem createFeeItem) {
        try{
            if(feeItemRepository.existsByFeeCode(createFeeItem.getFeeCode())){
                throw new InvalidRequestException("Fee Code already exists");
            }
            val feeItem = FeeItem.fromCommand(createFeeItem);
            return feeItemRepository.save(feeItem);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public FeeItem update(CreateFeeItem createFeeItem) {
        try{
            val feeItem = findById(createFeeItem.getId());
            return feeItemRepository.save(feeItem);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
