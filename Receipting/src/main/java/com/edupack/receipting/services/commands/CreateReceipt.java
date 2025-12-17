package com.edupack.receipting.services.commands;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.math.BigDecimal;

@Data
public class CreateReceipt {
    private Long id; // For update

    @NotNull
    private String receiptNumber;

    private LocalDate receiptDate;

    private Long student; // Student ID

    private String payerName;

    private Double amount;
    private String currency;

    private Long paymentMethod; // Payment Method ID

    private String paymentReference;

    private String bankDepositAccount;

    private String remarks;
}
