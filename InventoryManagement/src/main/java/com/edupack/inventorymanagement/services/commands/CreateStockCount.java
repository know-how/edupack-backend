package com.edupack.inventorymanagement.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.Date;
import java.util.Date;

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

    @NotBlank(message = "Warehouse should be provided")
    private Long warehouse;

    @NotBlank(message = "Product should be provided")
    private Long product;

    private Integer physicalCountQuantity;
    private Integer systemCountQuantity;
    private Integer discrepancy;
}
