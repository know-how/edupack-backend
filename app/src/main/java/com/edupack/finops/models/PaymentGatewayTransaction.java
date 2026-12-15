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
@Table(name = "payment_gateway_transaction")
public class PaymentGatewayTransaction extends BaseEntity {

    @Column(nullable = false, unique = true, length = 64)
    private String reference;

    @Column(nullable = false, length = 80)
    private String provider;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(nullable = false, length = 8)
    private String currency = "USD";

    @Column(nullable = false, length = 32)
    private String status = "PENDING";

    @Column(length = 160)
    private String customerName;

    @Column(length = 160)
    private String customerEmail;

    @Column(length = 500)
    private String description;

    private LocalDate transactionDate;

    @Column(length = 160)
    private String gatewayReference;

    @Column(length = 500)
    private String notes;

    @Column(name = "exchange_rate", precision = 19, scale = 8)
    private BigDecimal exchangeRate = BigDecimal.ONE;

    @Column(name = "base_amount", precision = 19, scale = 4)
    private BigDecimal baseAmount = BigDecimal.ZERO;

    @Column(name = "exchange_rate_version_id")
    private Long exchangeRateVersionId;
}
