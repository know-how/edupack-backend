package com.edupack.financialcore.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * Vote line (vote code) master managed by the financial module and shared with
 * Voucher Management and Procurement.
 */
@Entity
@Table(name = "finance_vote_line",
        uniqueConstraints = @UniqueConstraint(name = "uk_fin_vote_line_code", columnNames = "vote_code"))
@Data
@EqualsAndHashCode(callSuper = true)
public class VoteLine extends BaseEntity {

    @Column(name = "vote_code", nullable = false, length = 64)
    private String voteCode;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(name = "cost_center_id")
    private Long costCenterId;

    @Column(name = "fiscal_year_id")
    private Long fiscalYearId;

    @Column(name = "account_number", length = 20)
    private String accountNumber;

    @Column(name = "chart_vote_code", length = 64)
    private String chartVoteCode;

    @Column(length = 120)
    private String programme;

    @Column(name = "sub_programme", length = 120)
    private String subProgramme;

    @Column(length = 120)
    private String category;

    @Column(name = "sub_category", length = 120)
    private String subCategory;

    @Column(name = "budget_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal budgetAmount = BigDecimal.ZERO;

    @Column(length = 32)
    private String status = "ACTIVE";

    @Column(length = 500)
    private String notes;
}
