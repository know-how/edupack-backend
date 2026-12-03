package com.edupack.Leave.context.services.commands;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services.commands
 * @Date 15/09/2023
 */
@Data
public class CreateLeaveLedger {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Employee should be provided")
    private Long employee;

    @NotBlank(message = "Leave Type should be provided")
    private Long leaveType;

    @NotBlank(message = "Transaction date should be provided")
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate transactionDate;

    private String transactionType;

    private java.math.BigDecimal debit;

    private java.math.BigDecimal credit;

    private java.math.BigDecimal runningBalance;

    private String reference;

    private String notes;
}
