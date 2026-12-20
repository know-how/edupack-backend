package com.edupack.feesmanagement.services.commands;

import com.edupack.feesmanagement.Models.Enums.StudentCategory;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateFeeStructure {
    @JsonIgnore
    private Long id;

    private String name;

    @NotNull(message = "Programme should be provided")
    private Long program;

    @JsonAlias({"academicYearId"})
    @NotNull(message = "Academic year should be provided")
    private Long admissionAcademicYear;

    private Integer yearOfStudy = 1;

    private StudentCategory studentCategory = StudentCategory.LOCAL;

    @JsonAlias({"currencyId"})
    private Long currency;

    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
}
