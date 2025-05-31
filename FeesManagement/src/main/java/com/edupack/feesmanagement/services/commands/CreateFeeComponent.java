package com.edupack.feesmanagement.services.commands;

import com.edupack.feesmanagement.Models.Enums.Frequency;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.services.commands
 * @DATE : 04/26/2025
 */
@Data
public class CreateFeeComponent {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Fee type should be provided")
    private Long feeType;

    @NotBlank(message = "Academc year should be provided")
    private Long admissionAcademicYear;

    @NotBlank(message = "Program should be provided")
    private Long admissionProgram;

    @NotBlank(message = "Fee amount should be provided")
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private Frequency frequency;

    private Boolean isOptional;
}
