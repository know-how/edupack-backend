package com.edupack.feesmanagement.services.commands;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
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
public class CreateFeeStructure {
    @JsonIgnore
    private Long id;

    private String name; // e.g., "Computer Science - Year 1 Fees 2024"

    // --- Relationships ---
    @NotBlank(message ="Academic year should be provided")
    private Long program;

    @NotBlank(message ="Academic year should be provided")
    private Long admissionAcademicYear;

}
