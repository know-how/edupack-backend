package com.edupack.feesmanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.feesmanagement.Models.Enums.DiscountType;
import com.edupack.feesmanagement.services.commands.CreateDiscountCommand;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Entity
@Getter
@Setter
public class Discount extends BaseEntity {

    @Column(unique = true, nullable = false)
    private String code;

    @Column(nullable = false)
    private String name;

    private String description;

    @Enumerated(EnumType.STRING)
    private DiscountType discountType = DiscountType.PERCENTAGE;

    @Column(precision = 19, scale = 4, nullable = false)
    private BigDecimal value = BigDecimal.ZERO;

    @Column(name = "valid_from")
    private LocalDate validFrom;

    @Column(name = "valid_to")
    private LocalDate validTo;

    @Column(name = "requires_approval")
    private Boolean requiresApproval = false;

    @JsonIgnore
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "discount_fee_item",
            joinColumns = @JoinColumn(name = "discount_id"),
            inverseJoinColumns = @JoinColumn(name = "fee_item_id"))
    private Set<FeeItem> feeItems = new LinkedHashSet<>();

    @JsonProperty("feeItems")
    public List<Map<String, Object>> feeItemsSummary() {
        if (feeItems == null) return List.of();
        return feeItems.stream().map(item -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", item.getId());
            map.put("label", item.getName() + " (" + item.getFeeCode() + ")");
            map.put("name", item.getName());
            map.put("code", item.getFeeCode());
            return map;
        }).toList();
    }

    public static Discount fromCommand(CreateDiscountCommand createDiscount) {
        if (createDiscount == null) return null;
        Discount discount = new Discount();
        discount.update(createDiscount);
        return discount;
    }

    public void update(CreateDiscountCommand command) {
        this.setCode(command.getCode() == null ? null : command.getCode().trim().toUpperCase());
        this.setName(command.getName() == null || command.getName().isBlank()
                ? this.getCode() : command.getName().trim());
        this.setDescription(command.getDescription());
        this.setDiscountType(command.getDiscountType() == null ? DiscountType.PERCENTAGE : command.getDiscountType());
        this.setValue(command.getValue() == null ? BigDecimal.ZERO : command.getValue());
        this.setValidFrom(command.getValidFrom());
        this.setValidTo(command.getValidTo());
        this.setRequiresApproval(Boolean.TRUE.equals(command.getRequiresApproval()));
    }
}
