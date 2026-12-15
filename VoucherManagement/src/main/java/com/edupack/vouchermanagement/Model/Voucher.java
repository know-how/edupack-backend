package com.edupack.vouchermanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "voucher")
@Getter
@Setter
public class Voucher extends BaseEntity {

    @Column(name = "department_id")
    private Long departmentId;

    @Column(name = "date_requested")
    private LocalDate dateRequested;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "initiator", length = 120)
    private String initiator;

    @Column(name = "category", length = 64)
    private String category;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "stage_id")
    private VoucherStage stage;

    @Column(name = "type", length = 32)
    private String type;

    @Column(name = "status", length = 32)
    private String status = "PENDING";

    @Column(name = "beneficiary", length = 255)
    private String beneficiary;

    @Column(name = "beneficiary_account", length = 64)
    private String beneficiaryAccount;

    @Column(name = "vote_code", length = 64)
    private String voteCode;

    @Column(name = "budget_query", length = 8)
    private String budgetQuery;

    @Column(name = "source_account", length = 64)
    private String sourceAccount;

    @Column(name = "has_tax", length = 8)
    private String hasTax;

    @Column(name = "voucher_amount", precision = 19, scale = 4)
    private BigDecimal voucherAmount;

    @Column(name = "order_no")
    private Long orderNo;

    @Column(name = "contract_no", length = 64)
    private String contractNo;

    @Column(name = "invoice_no", length = 64)
    private String invoiceNo;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Column(name = "voucher_number", length = 64)
    private String voucherNumber;

    @Column(name = "demoted", length = 8)
    private String demoted = "no";

    @Column(name = "reversed", length = 8)
    private String reversed = "no";

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "classification_id")
    private VoucherClassification classification;
}
