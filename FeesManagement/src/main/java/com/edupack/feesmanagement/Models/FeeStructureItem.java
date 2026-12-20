package com.edupack.feesmanagement.Models;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
import com.edupack.feesmanagement.Models.Enums.BillingFrequency;
import com.edupack.feesmanagement.services.commands.CreateFeeStructureItem;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Getter
@Setter
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_fee_structure_item_pair", columnNames = {"fee_structure_id", "fee_item_id"}))
public class FeeStructureItem extends BaseEntity {

    @Column(precision = 19, scale = 4, nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private Boolean mandatory = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "billing_frequency", nullable = false, length = 30)
    private BillingFrequency billingFrequency = BillingFrequency.PER_YEAR;

    @Column(name = "due_offset_days")
    private Integer dueOffsetDays = 0;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    private FeeStructure feeStructure;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    private FeeItem feeItem;

    @JsonProperty("feeStructure")
    public Map<String, Object> feeStructureSummary() {
        if (feeStructure == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", feeStructure.getId());
        map.put("name", feeStructure.getName());
        return map;
    }

    @JsonProperty("feeItem")
    public Map<String, Object> feeItemSummary() {
        if (feeItem == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", feeItem.getId());
        map.put("name", feeItem.getName());
        map.put("code", feeItem.getFeeCode());
        map.put("feeCode", feeItem.getFeeCode());
        map.put("category", feeItem.getCategory() == null ? null : feeItem.getCategory().name());
        map.put("glAccount", feeItem.glAccountSummary());
        return map;
    }

    public static FeeStructureItem fromCommand(CreateFeeStructureItem createFeeStructureItem) {
        if (createFeeStructureItem == null) return null;
        FeeStructureItem feeStructureItem = new FeeStructureItem();
        feeStructureItem.update(createFeeStructureItem);
        return feeStructureItem;
    }

    public void update(CreateFeeStructureItem command) {
        this.setAmount(command.getAmount());
        this.setMandatory(command.getMandatory() == null ? true : command.getMandatory());
        this.setBillingFrequency(command.getBillingFrequency() == null ? BillingFrequency.PER_YEAR : command.getBillingFrequency());
        this.setDueOffsetDays(command.getDueOffsetDays() == null ? 0 : command.getDueOffsetDays());
        this.setSortOrder(command.getSortOrder() == null ? 0 : command.getSortOrder());
    }
}
