package com.edupack.inventorymanagement.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services.commands
 * @Date 09/10/2023
 */
@Data
public class CreateStockCount {
    @JsonIgnore
    private Long id;

    private LocalDate countDate;

    @NotNull(message = "Warehouse should be provided")
    private Long warehouse;

    @NotNull(message = "Product should be provided")
    private Long product;

    @NotNull(message = "Physical count quantity should be provided")
    @PositiveOrZero(message = "Physical count quantity cannot be negative")
    private Integer physicalCountQuantity;

    @PositiveOrZero(message = "System count quantity cannot be negative")
    private Integer systemCountQuantity;

    private Integer discrepancy;
}
