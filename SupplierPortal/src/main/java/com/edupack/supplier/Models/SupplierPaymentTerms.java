package com.edupack.supplier.Models;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.supplier.Models
 * @Date 10/10/2023
 */
@Schema(description = "Payment terms when delivering goods")
public enum SupplierPaymentTerms {

    @Schema(description = "Payment is due within 30 days from the date of invoice.")
    NET30,

    @Schema(description = "Payment is due within 60 days from the date of invoice.")
    NET60,

    @Schema(description = "Payment is due within 90 days from the date of invoice.")
    NET90,

    @Schema(description = "Payment is due immediately upon receipt of the invoice.")
    DUE_ON_RECEIPT,

    @Schema(description = "Payment is required before the products or services are delivered.")
    CASH_IN_ADVANCE,

    @Schema(description = "Payment is made at the time of delivery.")
    CASH_ON_DELIVERY,

    @Schema(description = "A financial instrument issued by a bank guaranteeing payment to the seller upon presentation of specified documents.")
    LETTER_OF_CREDIT,

    @Schema(description = "Payment is divided into multiple installments over a specified period.")
    PAYMENT_IN_INSTALLMENTS,

    @Schema(description = "Payment is delayed until a specific future date or event.")
    DEFERRED_PAYMENT,

    @Schema(description = "Payment is extended to the buyer on credit, allowing them to pay within a specified period, typically without interest.")
    TRADE_CREDIT
}
