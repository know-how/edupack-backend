package com.edupack.inventorymanagement.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services.commands
 * @Date 09/10/2023
 */
@Data
public class CreateInventoryValuation {
    @JsonIgnore
    private Long id;

    @NotNull(message = "Product should be provided")
    private Long product;

    @NotBlank(message = "Product description should be provided")
    private String itemDescription;

    @NotNull(message = "Quantity on hand should be provided")
    @PositiveOrZero(message = "Quantity on hand cannot be negative")
    private Integer quantityOnHand;

    @NotNull(message = "Cost price should be provided")
    @PositiveOrZero(message = "Cost price cannot be negative")
    private BigDecimal costPrice;

    @NotNull(message = "Total value should be provided")
    @PositiveOrZero(message = "Total value cannot be negative")
    private BigDecimal totalValue;

}
