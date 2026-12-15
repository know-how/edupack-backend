package com.edupack.inventorymanagement.services.commands;

import com.edupack.inventorymanagement.Models.enums.InventoryTransactionType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services.commands
 * @Date 09/10/2023
 */
@Data
public class CreateStockTransaction {
    @JsonIgnore
    private Long id;

    @NotNull(message = "Transaction type should be provided")
    private InventoryTransactionType transactionType;

    @NotNull(message = "Product should be provided")
    private Long product;

    @NotNull(message = "Quantity should be provided")
    private Integer quantity;

    @NotNull(message = "Warehouse should be provided")
    private Long warehouse;

    private Long destWarehouse;

    private Long purchaseOrderReference;

    private Long salesOrderReference;

    @NotNull(message = "Cost price should be provided")
    private BigDecimal costPrice;

    @NotNull(message = "Total cost should be provided")
    private BigDecimal totalValue;
}
