package com.edupack.parameters.paymentMethod.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.parameters.paymentMethod.services.commands
 * @DATE : 06/28/2025
 */
@Data
public class CreatePaymentMethod {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Payment method should be provided")
    private String name;

    private String description;

    @NotNull(message = "Currency for method should be provided")
    private Long currency;

    private String type = "OFFLINE";

    private String ledgerCode;

    private boolean requiresReference;

    private boolean requiresUpload;

    private String transactionFeeType = "NONE";

    private BigDecimal transactionFeeValue = BigDecimal.ZERO;
}
