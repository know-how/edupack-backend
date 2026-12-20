package com.edupack.assetmanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Account determination rules ("posting profile") for asset lifecycle events.
 * A profile with a classification id overrides the default (classification_id null).
 */
@Entity
@Table(name = "asset_posting_profile")
@Getter
@Setter
public class AssetPostingProfile extends BaseEntity {

    @Column(name = "classification_id")
    private Long classificationId;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(name = "asset_account_number", nullable = false, length = 20)
    private String assetAccountNumber = "1500";

    @Column(name = "accumulated_depreciation_account_number", nullable = false, length = 20)
    private String accumulatedDepreciationAccountNumber = "1600";

    @Column(name = "cip_account_number", nullable = false, length = 20)
    private String cipAccountNumber = "1550";

    @Column(name = "depreciation_expense_account_number", nullable = false, length = 20)
    private String depreciationExpenseAccountNumber = "5200";

    @Column(name = "maintenance_expense_account_number", nullable = false, length = 20)
    private String maintenanceExpenseAccountNumber = "5700";

    @Column(name = "impairment_loss_account_number", nullable = false, length = 20)
    private String impairmentLossAccountNumber = "5910";

    @Column(name = "accumulated_impairment_account_number", nullable = false, length = 20)
    private String accumulatedImpairmentAccountNumber = "1610";

    @Column(name = "disposal_gain_account_number", nullable = false, length = 20)
    private String disposalGainAccountNumber = "4400";

    @Column(name = "disposal_loss_account_number", nullable = false, length = 20)
    private String disposalLossAccountNumber = "5950";

    @Column(name = "payable_account_number", nullable = false, length = 20)
    private String payableAccountNumber = "2100";

    @Column(name = "intercompany_receivable_account_number", nullable = false, length = 20)
    private String intercompanyReceivableAccountNumber = "1800";

    @Column(name = "intercompany_payable_account_number", nullable = false, length = 20)
    private String intercompanyPayableAccountNumber = "2600";

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "classification_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private AssetClassification classification;

    @JsonProperty("classification")
    public Map<String, Object> classificationSummary() {
        if (classification == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", classification.getId());
        map.put("code", classification.getCode());
        map.put("classification", classification.getClassification());
        map.put("label", classification.getClassification());
        return map;
    }
}
