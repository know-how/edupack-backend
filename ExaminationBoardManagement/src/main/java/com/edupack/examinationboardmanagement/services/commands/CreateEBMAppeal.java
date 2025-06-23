package com.edupack.examinationboardmanagement.services.commands;

import com.edupack.examinationboardmanagement.Models.EBMBoardDecision;
import com.edupack.examinationboardmanagement.Models.enums.AppealStatus;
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
public class CreateEBMAppeal {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Student should be provided")
    private Long student;

    @NotBlank(message = "Board decision should be provided")
    private Long originaBoardDecision;

    @NotBlank(message = "Grounds for Appeal should be provided")
    private String groundsForAppeal;

    @NotBlank(message = "Supporting documents should be provided")
    private String supportingDocuments;

    @Enumerated(EnumType.STRING)
    @NotBlank(message = "Select appeal status should be provided")
    private AppealStatus status;

    @NotBlank(message = "Committee recommendation should be provided")
    private String committeeRecommendation;

    @NotBlank(message = "Final decision should be provided")
    private String finalDecision;

    private LocalDateTime decisionDate;
}
