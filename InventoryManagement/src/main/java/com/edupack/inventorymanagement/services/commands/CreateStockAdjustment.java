package com.edupack.inventorymanagement.services.commands;

import com.edupack.inventorymanagement.Models.enums.AdjumentType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services.commands
 * @Date 09/10/2023
 */
@Data
public class CreateStockAdjustment {
    @JsonIgnore
    private Long id;

    @NotNull(message = "Adjustment type should be provided")
    private AdjumentType adjustmentType;

    @NotNull(message = "Warehouse should be provided")
    private Long warehouse;

    @NotNull(message = "Item should be provided")
    private Long product;

    @NotNull(message = "Adjustment quantity should be provided")
    @Positive(message = "Adjustment quantity must be greater than zero")
    private Integer quantityAdjustment;

    @NotBlank(message = "Reason should be provided")
    private String reason;
}
