package com.edupack.feesmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.feesmanagement.Models.Enums.BillingFrequency;
import com.edupack.feesmanagement.Models.Enums.FeeStructureStatus;
import com.edupack.feesmanagement.Models.FeeItem;
import com.edupack.feesmanagement.Models.FeeStructure;
import com.edupack.feesmanagement.Models.FeeStructureItem;
import com.edupack.feesmanagement.Repositories.FeeItemRepository;
import com.edupack.feesmanagement.Repositories.FeeStructureItemRepository;
import com.edupack.feesmanagement.Repositories.FeeStructureRepository;
import com.edupack.feesmanagement.Repositories.FeeWaiverRepository;
import com.edupack.feesmanagement.services.FeeStructureItemService;
import com.edupack.feesmanagement.services.commands.CreateFeeStructureItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class FeeStructureItemServiceImpl
        extends DomainServiceImpl<FeeStructureItem, CreateFeeStructureItem, CreateFeeStructureItem>
        implements FeeStructureItemService {
    private final FeeStructureItemRepository feeStructureItemRepository;
    private final FeeItemRepository feeItemRepository;
    private final FeeStructureRepository feeStructureRepository;
    private final FeeWaiverRepository feeWaiverRepository;

    public FeeStructureItemServiceImpl(FeeStructureItemRepository feeStructureItemRepository,
                                       FeeItemRepository feeItemRepository,
                                       FeeStructureRepository feeStructureRepository,
                                       FeeWaiverRepository feeWaiverRepository) {
        super(feeStructureItemRepository);
        this.feeStructureItemRepository = feeStructureItemRepository;
        this.feeItemRepository = feeItemRepository;
        this.feeStructureRepository = feeStructureRepository;
        this.feeWaiverRepository = feeWaiverRepository;
    }

    @Override
    protected Class<FeeStructureItem> getEntityClass() {
        return FeeStructureItem.class;
    }

    @Override
    @Transactional
    public FeeStructureItem create(CreateFeeStructureItem command) {
        if (command == null) throw new InvalidRequestException("Fee structure item payload is required");
        FeeStructure structure = requireEditableStructure(command.getFeeStructure());
        FeeItem feeItem = requireFeeItem(command.getFeeItem());
        validate(command);
        if (feeStructureItemRepository.existsByFeeItem_IdAndFeeStructure_IdAndDeletedFalse(feeItem.getId(), structure.getId())) {
            throw new InvalidRequestException("Fee item '" + feeItem.getName() + "' is already in this fee structure");
        }
        FeeStructureItem item = FeeStructureItem.fromCommand(command);
        item.setFeeStructure(structure);
        item.setFeeItem(feeItem);
        item.setMandatory(command.getMandatory() == null ? true : command.getMandatory());
        item.setBillingFrequency(command.getBillingFrequency() == null ? BillingFrequency.PER_YEAR : command.getBillingFrequency());
        item.setDueOffsetDays(command.getDueOffsetDays() == null ? 0 : command.getDueOffsetDays());
        item.setSortOrder(command.getSortOrder() == null ? 0 : command.getSortOrder());
        item.setActive(true);
        item.setDeleted(false);
        return feeStructureItemRepository.save(item);
    }

    @Override
    @Transactional
    public FeeStructureItem update(CreateFeeStructureItem command) {
        if (command == null || command.getId() == null) throw new InvalidRequestException("Fee structure item id is required");
        FeeStructureItem item = findById(command.getId());
        FeeStructure structure = requireEditableStructure(command.getFeeStructure() == null
                ? (item.getFeeStructure() == null ? null : item.getFeeStructure().getId()) : command.getFeeStructure());
        FeeItem feeItem = requireFeeItem(command.getFeeItem() == null
                ? (item.getFeeItem() == null ? null : item.getFeeItem().getId()) : command.getFeeItem());
        validate(command);
        if (feeStructureItemRepository.existsByFeeItem_IdAndFeeStructure_IdAndDeletedFalseAndIdIsNot(
                feeItem.getId(), structure.getId(), item.getId())) {
            throw new InvalidRequestException("Fee item '" + feeItem.getName() + "' is already in this fee structure");
        }
        item.setFeeStructure(structure);
        item.setFeeItem(feeItem);
        item.update(command);
        return feeStructureItemRepository.save(item);
    }

    @Override
    @Transactional
    public void delete(long id) {
        FeeStructureItem item = findById(id);
        ensureEditable(item);
        ensureNotReferenced(item.getId());
        super.delete(id);
    }

    @Override
    @Transactional
    public void pseudoDelete(long id) {
        FeeStructureItem item = findById(id);
        ensureEditable(item);
        ensureNotReferenced(item.getId());
        super.pseudoDelete(id);
    }

    private FeeStructure requireEditableStructure(Long structureId) {
        if (structureId == null) throw new InvalidRequestException("Fee structure is required");
        FeeStructure structure = feeStructureRepository.findById(structureId)
                .filter(s -> !s.isDeleted())
                .orElseThrow(() -> new InvalidRequestException("Fee structure not found: " + structureId));
        if (structure.getStatus() != FeeStructureStatus.DRAFT) {
            throw new InvalidRequestException("Fee structure is " + structure.getStatus()
                    + " and locked; only DRAFT fee structures can have items changed. Create a new version to edit.");
        }
        return structure;
    }

    private void ensureEditable(FeeStructureItem item) {
        FeeStructure structure = item.getFeeStructure();
        if (structure != null && structure.getStatus() != FeeStructureStatus.DRAFT) {
            throw new InvalidRequestException("Published or archived fee structures are locked; create a new version to edit items");
        }
    }

    private void ensureNotReferenced(Long itemId) {
        long waivers = feeWaiverRepository.countByFeeStructureItem_IdAndDeletedFalse(itemId);
        if (waivers > 0) {
            throw new InvalidRequestException("Fee structure item is used by " + waivers + " fee waiver(s); remove those first");
        }
    }

    private FeeItem requireFeeItem(Long feeItemId) {
        if (feeItemId == null) throw new InvalidRequestException("Fee item is required");
        FeeItem feeItem = feeItemRepository.findById(feeItemId)
                .filter(i -> !i.isDeleted())
                .orElseThrow(() -> new InvalidRequestException("Fee item not found: " + feeItemId));
        if (!feeItem.isActive()) throw new InvalidRequestException("Fee item '" + feeItem.getName() + "' is inactive");
        return feeItem;
    }

    private void validate(CreateFeeStructureItem command) {
        if (command.getAmount() == null || command.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidRequestException("Amount must be greater than zero");
        }
        if (command.getBillingFrequency() != null) {
            try { BillingFrequency.valueOf(command.getBillingFrequency().name()); }
            catch (Exception ex) { throw new InvalidRequestException("Unknown billing frequency"); }
        }
    }
}
