package com.edupack.feesmanagement.services.commands;

import com.edupack.feesmanagement.Models.FeeItem;
import com.edupack.feesmanagement.Models.FeeStructure;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.services.commands
 * @DATE : 06/24/2025
 */
@Data
public class CreateFeeStructureItem {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Amount should be provided")
    @Column(precision = 19, scale = 4, nullable = false)
    private BigDecimal amount;

    @NotBlank(message = "Fee structure should be provided")
    private Long feeStructure;

    @NotBlank(message = "Fee Item should be provided")
    private Long feeItem;
}
