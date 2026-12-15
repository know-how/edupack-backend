package com.edupack.paymentplan.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "payment_plan",
        uniqueConstraints = @UniqueConstraint(name = "uk_payment_plan_number", columnNames = "plan_number"))
@Getter
@Setter
public class PaymentPlan extends BaseEntity {

    @Column(name = "plan_number", nullable = false, length = 64)
    private String planNumber;

    @Column(name = "account_number", nullable = false, length = 64)
    private String accountNumber;

    @Column(name = "customer_name", length = 255)
    private String customerName;

    @Column(name = "tariff_code", length = 64)
    private String tariffCode;

    @Column(name = "debt", precision = 19, scale = 2)
    private BigDecimal debt;

    @Column(name = "repayment_period")
    private Integer repaymentPeriod;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "deposit", precision = 19, scale = 2)
    private BigDecimal deposit;

    @Column(name = "credit", precision = 19, scale = 2)
    private BigDecimal credit;

    @Column(name = "plan_status", length = 32)
    private String planStatus = "PENDING";
}
