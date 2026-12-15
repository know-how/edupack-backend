package com.edupack.inventorymanagement.services.commands;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/**
 * Command used to move stock between two warehouses.
 */
@Data
public class CreateStockTransfer {

    @NotNull(message = "Product should be provided")
    private Long productId;

    @NotNull(message = "Source warehouse should be provided")
    private Long fromWarehouseId;

    @NotNull(message = "Destination warehouse should be provided")
    private Long toWarehouseId;

    @NotNull(message = "Transfer quantity should be provided")
    @Positive(message = "Transfer quantity must be greater than zero")
    private Integer quantity;

    private String reason;
}
