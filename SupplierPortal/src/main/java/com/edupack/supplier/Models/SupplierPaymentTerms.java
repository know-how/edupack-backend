package com.edupack.supplier.Models;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.supplier.Models
 * @Date 10/10/2023
 */
@ApiModel(description = "Payment of when delivering goods")
public enum SupplierPaymentTerms {
    @ApiModelProperty(value = "Payment is due within 30 days from the date of invoice.")
    NET30,
    @ApiModelProperty(value = "Payment is due within 60 days from the date of invoice.")
    NET60,
    @ApiModelProperty(value = "Payment is due within 90 days from the date of invoice.")
    NET90,
    @ApiModelProperty(value = "Payment is due immediately upon receipt of the invoice.")
    DUE_ON_RECEIPT,
    @ApiModelProperty(value = "Payment is required before the products or services are delivered.")
    CASH_IN_ADVANCE,
    @ApiModelProperty(value = "Payment is made at the time of delivery.")
    CASH_ON_DELIVERY,
    @ApiModelProperty(value = "A financial instrument issued by a bank guaranteeing payment to the seller upon presentation of specified documents.")
    LETTER_OF_CREDIT,
    @ApiModelProperty(value = "Payment is divided into multiple installments over a specified period.")
    PAYMENT_IN_INSTALLMENTS,
    @ApiModelProperty(value = "Payment is delayed until a specific future date or event.")
    DEFERRED_PAYMENT,
    @ApiModelProperty(value = "Payment is extended to the buyer on credit, allowing them to pay within a specified period, typically without interest.")
    TRADE_CREDIT
}
