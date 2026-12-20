package com.edupack.feesmanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.feesmanagement.Models.Enums.FeeCategory;
import com.edupack.feesmanagement.services.commands.CreateFeeItem;
import com.edupack.financialcore.Model.ChartOfAccount;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Setter
@Getter
public class FeeItem extends BaseEntity {

    @Column(unique = true, nullable = false)
    private String feeCode;

    private String name;
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private FeeCategory category = FeeCategory.OTHER;

    /** Boxed Boolean avoids Lombok isRefundable/setRefundable JSON & mapping ambiguity. */
    @Column(nullable = false)
    private Boolean refundable = false;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gl_account_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private ChartOfAccount glAccount;

    @JsonProperty("glAccount")
    public Map<String, Object> glAccountSummary() {
        if (glAccount == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", glAccount.getId());
        map.put("accountNumber", glAccount.getAccountNumber());
        map.put("label", glAccount.getAccountNumber() + " - " + glAccount.getAccountName());
        map.put("name", glAccount.getAccountName());
        map.put("accountName", glAccount.getAccountName());
        map.put("accountType", glAccount.getAccountType());
        return map;
    }

    public static FeeItem fromCommand(CreateFeeItem createFeeItem) {
        if (createFeeItem == null) return null;
        FeeItem feeItem = new FeeItem();
        feeItem.update(createFeeItem);
        return feeItem;
    }

    public void update(CreateFeeItem createFeeItem) {
        this.setFeeCode(createFeeItem.getFeeCode() == null ? null : createFeeItem.getFeeCode().trim().toUpperCase());
        this.setName(createFeeItem.getName());
        this.setDescription(createFeeItem.getDescription());
        this.setCategory(createFeeItem.getCategory() == null ? FeeCategory.OTHER : createFeeItem.getCategory());
        this.setRefundable(Boolean.TRUE.equals(createFeeItem.getRefundable()));
    }
}
