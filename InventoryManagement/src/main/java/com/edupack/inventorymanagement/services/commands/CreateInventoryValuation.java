package com.edupack.inventorymanagement.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Date;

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

    @NotBlank(message = "Product should be provided")
    private Long product;

    @NotBlank(message = "Product description should be provided")
    private String itemDescription;

    @NotBlank(message = "Quantity on hand should be provided")
    private Integer quantityOnHand;

    @NotNull(message = "Cost price should be provided")
    private BigDecimal costPrice;

    @NotNull(message = "Total value should be provided")
    private BigDecimal totalValue;

}
