package com.edupack.feesmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.feesmanagement.Models.FeeItem;
import com.edupack.feesmanagement.Models.Enums.FeeCategory;
import com.edupack.feesmanagement.Repositories.DiscountRepository;
import com.edupack.feesmanagement.Repositories.FeeItemRepository;
import com.edupack.feesmanagement.Repositories.FeeStructureItemRepository;
import com.edupack.feesmanagement.services.FeeItemService;
import com.edupack.feesmanagement.services.commands.CreateFeeItem;
import com.edupack.financialcore.Model.ChartOfAccount;
import com.edupack.financialcore.Repositories.ChartOfAccountRepository;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeeItemServiceImpl extends DomainServiceImpl<FeeItem, CreateFeeItem, CreateFeeItem>
        implements FeeItemService {
    private final FeeItemRepository feeItemRepository;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final FeeStructureItemRepository feeStructureItemRepository;
    private final DiscountRepository discountRepository;

    public FeeItemServiceImpl(FeeItemRepository feeItemRepository,
                              ChartOfAccountRepository chartOfAccountRepository,
                              FeeStructureItemRepository feeStructureItemRepository,
                              DiscountRepository discountRepository) {
        super(feeItemRepository);
        this.feeItemRepository = feeItemRepository;
        this.chartOfAccountRepository = chartOfAccountRepository;
        this.feeStructureItemRepository = feeStructureItemRepository;
        this.discountRepository = discountRepository;
    }

    @Override
    protected Class<FeeItem> getEntityClass() {
        return FeeItem.class;
    }

    @Override
    @Transactional
    public FeeItem create(CreateFeeItem createFeeItem) {
        if (createFeeItem == null) throw new InvalidRequestException("Fee item payload is required");
        String code = normalizeCode(createFeeItem.getFeeCode());
        if (feeItemRepository.existsByFeeCodeIgnoreCaseAndDeletedFalse(code)) {
            throw new InvalidRequestException("Fee code already exists: " + code);
        }
        validate(createFeeItem);
        val feeItem = FeeItem.fromCommand(createFeeItem);
        feeItem.setFeeCode(code);
        feeItem.setGlAccount(resolveAccount(createFeeItem.getGlAccountId()));
        feeItem.setCategory(createFeeItem.getCategory() == null ? FeeCategory.OTHER : createFeeItem.getCategory());
        feeItem.setRefundable(Boolean.TRUE.equals(createFeeItem.getRefundable()));
        feeItem.setActive(createFeeItem.getActive() == null || createFeeItem.getActive());
        feeItem.setDeleted(false);
        return feeItemRepository.save(feeItem);
    }

    @Override
    @Transactional
    public FeeItem update(CreateFeeItem createFeeItem) {
        if (createFeeItem == null || createFeeItem.getId() == null) throw new InvalidRequestException("Fee item id is required");
        val feeItem = findById(createFeeItem.getId());
        String code = normalizeCode(createFeeItem.getFeeCode());
        if (feeItemRepository.existsByFeeCodeIgnoreCaseAndDeletedFalseAndIdIsNot(code, feeItem.getId())) {
            throw new InvalidRequestException("Fee code already exists: " + code);
        }
        validate(createFeeItem);
        feeItem.update(createFeeItem);
        feeItem.setFeeCode(code);
        feeItem.setGlAccount(resolveAccount(createFeeItem.getGlAccountId()));
        if (createFeeItem.getActive() != null) feeItem.setActive(createFeeItem.getActive());
        return feeItemRepository.save(feeItem);
    }

    @Override
    @Transactional
    public void delete(long id) {
        ensureNotReferenced(id);
        super.delete(id);
    }

    @Override
    @Transactional
    public void pseudoDelete(long id) {
        ensureNotReferenced(id);
        super.pseudoDelete(id);
    }

    private void ensureNotReferenced(long id) {
        long structures = feeStructureItemRepository.countByFeeItem_IdAndDeletedFalse(id);
        long discounts = discountRepository.countByFeeItems_IdAndDeletedFalse(id);
        if (structures > 0 || discounts > 0) {
            throw new InvalidRequestException("Fee item is referenced by " + structures
                    + " fee structure item(s) and " + discounts + " discount(s); remove those references first");
        }
    }

    private ChartOfAccount resolveAccount(Long glAccountId) {
        if (glAccountId == null) throw new InvalidRequestException("GL account is required for a fee item");
        return chartOfAccountRepository.findByIdAndDeletedFalse(glAccountId)
                .orElseThrow(() -> new InvalidRequestException("GL account not found: " + glAccountId));
    }

    private void validate(CreateFeeItem command) {
        if (command.getName() == null || command.getName().isBlank()) {
            throw new InvalidRequestException("Fee name is required");
        }
        if (command.getGlAccountId() == null) {
            throw new InvalidRequestException("GL account is required");
        }
        if (command.getCategory() != null) {
            try { FeeCategory.valueOf(command.getCategory().name()); }
            catch (Exception ex) { throw new InvalidRequestException("Unknown fee category"); }
        }
    }

    private String normalizeCode(String raw) {
        if (raw == null || raw.isBlank()) throw new InvalidRequestException("Fee code is required");
        return raw.trim().toUpperCase();
    }
}
