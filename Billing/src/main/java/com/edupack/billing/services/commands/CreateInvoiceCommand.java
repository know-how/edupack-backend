package com.edupack.billing.services.commands;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class CreateInvoiceCommand {

    private Long studentAccountId;

    private Long billingRunId;

    private Long feeStructureId;

    private Long fiscalYearId;

    private LocalDate invoiceDate;

    private LocalDate dueDate;

    private String currency = "USD";

    private BigDecimal taxTotal;

    private Long issuedBy;

    private String notes;

    private List<CreateInvoiceLineCommand> lines;
}
