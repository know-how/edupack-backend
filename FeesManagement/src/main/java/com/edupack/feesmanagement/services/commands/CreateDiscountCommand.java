package com.edupack.feesmanagement.services.commands;

import com.edupack.feesmanagement.Models.Enums.DiscountType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.services.commands
 * @DATE : 04/28/2025
 */
@Data
public class CreateDiscountCommand {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Discount code is required")
    private String code;

    private String description;

    @Enumerated(EnumType.STRING)
    private DiscountType discountType;
}
