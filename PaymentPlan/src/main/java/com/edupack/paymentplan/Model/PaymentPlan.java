package com.edupack.paymentplan.Model;

import com.edupack.billing.Model.StudentAccount;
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
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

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

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_number", referencedColumnName = "account_number", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private StudentAccount studentAccount;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tariff_code", referencedColumnName = "tariff_code", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private PaymentPlanTariff tariff;

    @JsonProperty("studentAccount")
    public Map<String, Object> studentAccountSummary() {
        if (studentAccount == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", studentAccount.getId());
        map.put("accountNumber", studentAccount.getAccountNumber());
        map.put("currency", studentAccount.getCurrency());
        map.put("status", studentAccount.getStatus());
        map.put("label", studentAccount.getAccountNumber());
        Map<String, Object> student = studentAccount.studentSummary();
        if (student != null) map.put("student", student);
        return map;
    }

    @JsonProperty("tariff")
    public Map<String, Object> tariffSummary() {
        if (tariff == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", tariff.getId());
        map.put("tariffCode", tariff.getTariffCode());
        map.put("tariffName", tariff.getTariffName());
        map.put("minAmount", tariff.getMinAmount());
        map.put("maxPeriod", tariff.getMaxPeriod());
        map.put("label", tariff.getTariffName() + " (" + tariff.getTariffCode() + ")");
        return map;
    }
}
