package com.edupack.feesmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.feesmanagement.Models.FeeStructureItem;
import com.edupack.feesmanagement.Repositories.FeeItemRepository;
import com.edupack.feesmanagement.Repositories.FeeStructureItemRepository;
import com.edupack.feesmanagement.Repositories.FeeStructureRepository;
import com.edupack.feesmanagement.services.FeeStructureItemService;
import com.edupack.feesmanagement.services.commands.CreateFeeStructureItem;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.services.serviceImpl
 * @DATE : 06/24/2025
 */
@Service
public class FeeStructureItemServiceImpl extends DomainServiceImpl<FeeStructureItem, CreateFeeStructureItem,CreateFeeStructureItem> implements
        FeeStructureItemService {
    private final FeeStructureItemRepository feeStructureItemRepository;
    private final FeeItemRepository feeItemRepository;
    private final FeeStructureRepository feeStructureRepository;

    public FeeStructureItemServiceImpl(FeeStructureItemRepository feeStructureItemRepository, FeeItemRepository feeItemRepository, FeeStructureRepository feeStructureRepository) {
        super(feeStructureItemRepository);
        this.feeStructureItemRepository = feeStructureItemRepository;
        this.feeItemRepository = feeItemRepository;
        this.feeStructureRepository = feeStructureRepository;
    }

    @Override
    protected Class<FeeStructureItem> getEntityClass() {
        return null;
    }

    @Override
    public FeeStructureItem create(CreateFeeStructureItem createFeeStructureItem) {
        try{
            if(feeStructureItemRepository.existsByFeeItem_IdAndFeeStructure_Id(createFeeStructureItem.getFeeItem(), createFeeStructureItem.getFeeStructure())){
                throw new InvalidRequestException("Fee structure item already exists");
            }
            val feeStructure = feeStructureRepository.findById(createFeeStructureItem.getFeeStructure())
                    .orElseThrow(() -> new InvalidRequestException("Fee structure item does not exist"));
            val feeItem = feeItemRepository.findById(createFeeStructureItem.getFeeItem())
                    .orElseThrow(() -> new InvalidRequestException("Fee item does not exist"));
            val feeStructureItem = FeeStructureItem.fromCommand(createFeeStructureItem);
            feeStructureItem.setFeeStructure(feeStructure);
            feeStructureItem.setFeeItem(feeItem);
            return feeStructureItemRepository.save(feeStructureItem);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public FeeStructureItem update(CreateFeeStructureItem createFeeStructureItem) {
        try{
            if(feeStructureItemRepository.existsByFeeItem_IdAndFeeStructure_IdAndIdIsNot(createFeeStructureItem.getFeeItem(), createFeeStructureItem.getFeeStructure(), createFeeStructureItem.getId())){
                throw new InvalidRequestException("Fee structure item already exists");
            }
            val feeStructure = feeStructureRepository.findById(createFeeStructureItem.getFeeStructure())
                    .orElseThrow(() -> new InvalidRequestException("Fee structure item does not exist"));
            val feeItem = feeItemRepository.findById(createFeeStructureItem.getFeeItem())
                    .orElseThrow(() -> new InvalidRequestException("Fee item does not exist"));
            val feeStructureItem = findById(createFeeStructureItem.getId());
            feeStructureItem.setFeeStructure(feeStructure);
            feeStructureItem.setFeeItem(feeItem);
            feeStructureItem.update(createFeeStructureItem);
            return feeStructureItemRepository.save(feeStructureItem);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
