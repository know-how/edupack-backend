package com.edupack.feesmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.feesmanagement.Models.Discount;
import com.edupack.feesmanagement.Models.Enums.DiscountType;
import com.edupack.feesmanagement.Models.FeeItem;
import com.edupack.feesmanagement.Repositories.DiscountRepository;
import com.edupack.feesmanagement.Repositories.FeeItemRepository;
import com.edupack.feesmanagement.Repositories.StudentDiscountRepository;
import com.edupack.feesmanagement.services.DiscountService;
import com.edupack.feesmanagement.services.commands.CreateDiscountCommand;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class DiscountServiceImpl extends DomainServiceImpl<Discount, CreateDiscountCommand, CreateDiscountCommand>
        implements DiscountService {
    private final DiscountRepository discountRepository;
    private final FeeItemRepository feeItemRepository;
    private final StudentDiscountRepository studentDiscountRepository;

    public DiscountServiceImpl(DiscountRepository discountRepository,
                               FeeItemRepository feeItemRepository,
                               StudentDiscountRepository studentDiscountRepository) {
        super(discountRepository);
        this.discountRepository = discountRepository;
        this.feeItemRepository = feeItemRepository;
        this.studentDiscountRepository = studentDiscountRepository;
    }

    @Override
    protected Class<Discount> getEntityClass() {
        return Discount.class;
    }

    @Override
    @Transactional
    public Discount create(CreateDiscountCommand command) {
        if (command == null) throw new InvalidRequestException("Discount payload is required");
        validate(command);
        String code = normalizeCode(command.getCode());
        if (discountRepository.existsByCodeIgnoreCaseAndDeletedFalse(code)) {
            throw new InvalidRequestException("Discount code already exists: " + code);
        }
        Discount discount = Discount.fromCommand(command);
        discount.setCode(code);
        discount.setFeeItems(resolveFeeItems(command.getFeeItemIds()));
        discount.setActive(command.getActive() == null || command.getActive());
        discount.setDeleted(false);
        return discountRepository.save(discount);
    }

    @Override
    @Transactional
    public Discount update(CreateDiscountCommand command) {
        if (command == null || command.getId() == null) throw new InvalidRequestException("Discount id is required");
        Discount discount = findById(command.getId());
        validate(command);
        String code = normalizeCode(command.getCode());
        if (discountRepository.existsByCodeIgnoreCaseAndDeletedFalseAndIdIsNot(code, discount.getId())) {
            throw new InvalidRequestException("Discount code already exists: " + code);
        }
        discount.update(command);
        discount.setCode(code);
        discount.setFeeItems(resolveFeeItems(command.getFeeItemIds()));
        if (command.getActive() != null) discount.setActive(command.getActive());
        return discountRepository.save(discount);
    }

    @Override
    @Transactional
    public void delete(long id) {
        ensureNotUsed(id);
        super.delete(id);
    }

    @Override
    @Transactional
    public void pseudoDelete(long id) {
        ensureNotUsed(id);
        super.pseudoDelete(id);
    }

    private void ensureNotUsed(long id) {
        long usages = studentDiscountRepository.countByDiscount_IdAndDeletedFalse(id);
        if (usages > 0) {
            throw new InvalidRequestException("Discount is assigned to " + usages + " student(s); remove those assignments first");
        }
    }

    private void validate(CreateDiscountCommand command) {
        String name = command.getName() == null || command.getName().isBlank() ? command.getCode() : command.getName();
        if (name == null || name.isBlank()) throw new InvalidRequestException("Discount name is required");
        DiscountType type = command.getDiscountType() == null ? DiscountType.PERCENTAGE : command.getDiscountType();
        BigDecimal value = command.getValue() == null ? BigDecimal.ZERO : command.getValue();
        if (value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidRequestException("Discount value must be greater than zero");
        }
        if (type == DiscountType.PERCENTAGE && value.compareTo(new BigDecimal("100")) > 0) {
            throw new InvalidRequestException("Percentage discount cannot exceed 100");
        }
        if (command.getValidFrom() != null && command.getValidTo() != null
                && command.getValidTo().isBefore(command.getValidFrom())) {
            throw new InvalidRequestException("Valid to date must be on or after valid from date");
        }
    }

    private Set<FeeItem> resolveFeeItems(List<Long> ids) {
        Set<FeeItem> items = new LinkedHashSet<>();
        if (ids == null) return items;
        for (Long id : ids) {
            if (id == null) continue;
            FeeItem item = feeItemRepository.findById(id)
                    .filter(i -> !i.isDeleted())
                    .orElseThrow(() -> new InvalidRequestException("Fee item not found: " + id));
            items.add(item);
        }
        return items;
    }

    private String normalizeCode(String raw) {
        if (raw == null || raw.isBlank()) throw new InvalidRequestException("Discount code is required");
        return raw.trim().toUpperCase();
    }
}
