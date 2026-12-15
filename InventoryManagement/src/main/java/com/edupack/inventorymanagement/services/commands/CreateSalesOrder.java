package com.edupack.inventorymanagement.services.commands;

import com.edupack.inventorymanagement.Models.enums.Status;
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
public class CreateSalesOrder {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Sales order number should be provided")
    private String salesOrderNumber;

    @NotNull(message = "Customer details should be provided")
    private Long customer;

    @NotNull(message = "Order date should be provided")
    private LocalDate orderDate;

    @NotNull(message = "Shipping date should be provided")
    private LocalDate expectedShippingDate;

    private Status status;

    @NotEmpty(message = "Items should be provided")
    private List<Long> orderedItems;
}
