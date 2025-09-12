package com.edupack.feesmanagement.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.services.commands
 * @DATE : 06/24/2025
 */
@Data
public class CreateFeeItem {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Fee code should be provided")
    private String feeCode; // e.g., "TUITION", "LAB_FEE"

    @NotBlank(message = "Fee name should be provided")
    private String name;

    @NotBlank(message = "Fee description should be provided")
    private String description;

    private boolean isRefundable;
}
