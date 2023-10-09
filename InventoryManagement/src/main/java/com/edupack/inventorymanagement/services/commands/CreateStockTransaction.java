package com.edupack.inventorymanagement.services.commands;

import com.edupack.inventorymanagement.Models.InventoryCustomer;
import com.edupack.inventorymanagement.Models.enums.InventoryTransactionType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.persistence.OneToOne;
import javax.validation.constraints.NotBlank;
import java.util.Date;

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

    @NotBlank(message = "Transaction type should be provided")
    private InventoryTransactionType transactionType;

    @NotBlank(message = "Product should  be provided")
    private Long product;

    @NotBlank(message = "Quantity should be provided")
    private Integer quantity;

    @NotBlank(message = "Warehouse should be provided")
    private Long warehouse;

    private Long supplier;

    @NotBlank(message = "Customer should be provided")
    private InventoryCustomer customer;

    @NotBlank(message = "Purchase order should be provided")
    private Long purchaseOrderReference;

    @NotBlank(message = "Sales order reference should be provided")
    private Long salesOrderReference;

    @NotBlank(message = "cost price should be provide")
    private Double costPrice;

    @NotBlank(message = "Total cost should be provided")
    private Double totalValue;
}
