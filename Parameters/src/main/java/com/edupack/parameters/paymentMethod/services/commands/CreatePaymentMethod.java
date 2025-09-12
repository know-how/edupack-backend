package com.edupack.parameters.paymentMethod.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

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

    @NotBlank(message = "Currency for method should be provided")
    private Long currency;
}
