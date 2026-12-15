package com.edupack.inventorymanagement.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services.commands
 * @Date 09/10/2023
 */
@Data
public class CreatePurchaseOrder {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Purchase order number should be provided")
    private String purchaseOrderNumber;

    @NotBlank(message = "Product supplier should be provided")
    private String supplierCode;

    private String supplierName;

    @NotNull(message = "Date order should be provided")
    private LocalDate orderDate;

    @NotNull(message = "Expected delivery date should be provided")
    private LocalDate expectedDeliveryDate;

    @NotBlank(message = "Order status should be provided")
    private String status;

    @NotEmpty(message = "Items should be provided")
    private List<Long> orderedItems;
}
