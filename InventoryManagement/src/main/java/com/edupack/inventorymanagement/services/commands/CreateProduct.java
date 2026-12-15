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
public class CreateProduct {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Product name should be provided")
    private String itemName;

    @NotBlank(message = "Product code should be provided")
    private String itemCode;

    @NotBlank(message = "Product description should be provided")
    private String description;

    @NotNull(message = "Product reorder level should be provided")
    @PositiveOrZero(message = "Product reorder level cannot be negative")
    private Integer reorderLevel;

    @NotNull(message = "Product cost price should be provided")
    @PositiveOrZero(message = "Product cost price cannot be negative")
    private BigDecimal costPrice;


}
