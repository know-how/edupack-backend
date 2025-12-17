package com.edupack.receipting.services.commands;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.math.BigDecimal;

@Data
public class CreateSupplierInvoice {
    private Long id; // For update

    @NotNull
    private String invoiceNumber;

    private Long supplier; // Supplier ID

    private LocalDate invoiceDate;
    private LocalDate dueDate;

    private Double totalAmount;
    private String currency;

    private String remarks;
}
