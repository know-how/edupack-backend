package com.edupack.finops.models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "payment_plan_record")
public class PaymentPlanRecord extends BaseEntity {

    @Column(nullable = false, unique = true, length = 64)
    private String planNumber;

    @Column(nullable = false, length = 160)
    private String customerName;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal totalAmount;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal installmentAmount;

    @Column(nullable = false, length = 8)
    private String currency = "USD";

    private LocalDate startDate;
    private LocalDate endDate;

    @Column(nullable = false, length = 32)
    private String status = "DRAFT";

    @Column(length = 500)
    private String notes;

    @Column(name = "exchange_rate", precision = 19, scale = 8)
    private BigDecimal exchangeRate = BigDecimal.ONE;

    @Column(name = "base_amount", precision = 19, scale = 4)
    private BigDecimal baseAmount = BigDecimal.ZERO;

    @Column(name = "exchange_rate_version_id")
    private Long exchangeRateVersionId;
}
