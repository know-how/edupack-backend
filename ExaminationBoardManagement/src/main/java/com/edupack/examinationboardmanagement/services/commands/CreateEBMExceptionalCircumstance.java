package com.edupack.examinationboardmanagement.services.commands;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.examinationboardmanagement.Models.enums.ExceptionalCircumstanceStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.services.commands
 * @DATE : 06/22/2025
 */
@Data
public class CreateEBMExceptionalCircumstance {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Student should be provided")
    private Long student;

    @NotBlank(message = "Student reason should be provided")
    private String reason; //student stated reason

    @NotBlank(message = "Student supporting documents should be provided")
    private String supportingDocumentation;

    private LocalDateTime submissionDate;

    @NotBlank(message = "Status should be provided")
    private ExceptionalCircumstanceStatus exceptionalCircumstanceStatus;

    @NotBlank(message = "Committee recommendation should be provided")
    private String committeeRecommendation;

    private LocalDateTime decisionDate;
}
