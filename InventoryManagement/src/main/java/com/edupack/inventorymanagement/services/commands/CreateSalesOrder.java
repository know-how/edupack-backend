package com.edupack.inventorymanagement.services.commands;

import com.edupack.inventorymanagement.Models.InventoryCustomer;
import com.edupack.inventorymanagement.Models.InventoryProduct;
import com.edupack.inventorymanagement.Models.enums.Status;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.Date;
import java.util.Date;
import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.inventorymanagement.services.commands
 * @Date 09/10/2023
 */
@Data
public class CreateSalesOrder {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Sales order number should be provided")
    private String salesOrderNumber;

    @NotBlank(message = "Customer details should be provided")
    private Long customer;

    @NotBlank(message = "Order date should be provided")
    private LocalDate orderDate;

    @NotBlank(message = "Shipping date should be provided")
    private LocalDate expectedShippingDate;


    private Status status;

    @NotBlank(message = "items should be provided")
    private List<Long> orderedItems;
}
