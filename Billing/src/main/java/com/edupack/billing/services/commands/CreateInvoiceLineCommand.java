package com.edupack.billing.services.commands;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateInvoiceLineCommand {

    private Long feeItemId;

    private Long feeStructureItemId;

    private String lineType = "OTHER";

    private String description;

    private BigDecimal quantity = BigDecimal.ONE;

    private BigDecimal unitAmount = BigDecimal.ZERO;

    private BigDecimal discountAmount = BigDecimal.ZERO;

    /** Optional explicit revenue ledger account; falls back to the run/fee type mapping. */
    private Long glRevenueAccountId;

    private Long costCenterId;

    private boolean refundable = false;
}
