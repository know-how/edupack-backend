package com.edupack.feesmanagement.services.commands;

import com.edupack.feesmanagement.Models.Enums.BillingFrequency;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateFeeStructureItem {
    @JsonIgnore
    private Long id;

    @NotNull(message = "Amount should be provided")
    @DecimalMin(value = "0.0001", message = "Amount must be positive")
    private BigDecimal amount;

    @NotNull(message = "Fee structure should be provided")
    private Long feeStructure;

    @NotNull(message = "Fee item should be provided")
    private Long feeItem;

    private Boolean mandatory = true;
    private BillingFrequency billingFrequency = BillingFrequency.PER_YEAR;
    private Integer dueOffsetDays = 0;
    private Integer sortOrder = 0;
}
