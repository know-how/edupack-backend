package com.edupack.inventorymanagement.services.commands;

import com.edupack.inventorymanagement.Models.enums.AdjumentType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.util.Date;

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

    @NotBlank(message = "Adjustment type should be provided")
    private AdjumentType adjustmentType;

    @NotBlank(message = "Warehouse should be provided")
    private Long warehouse;

    @NotBlank(message = "Item sholud be provided")
    private Long product;

    @NotBlank(message = "Adjustment quantity should be provided")
    private Integer quantityAdjustment;

    @NotBlank(message = "Reason should be provided")
    private String reason;
}
