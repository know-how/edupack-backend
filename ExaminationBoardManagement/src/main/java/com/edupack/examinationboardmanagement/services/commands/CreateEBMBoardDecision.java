package com.edupack.examinationboardmanagement.services.commands;

import com.edupack.examinationboardmanagement.Models.enums.DecisionType;
import com.edupack.usermanager.user.model.User;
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
public class CreateEBMBoardDecision {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Examination Board meeting should be provided")
    private Long meeting;

    @Enumerated(EnumType.STRING)
    private DecisionType decisionType;

    @NotBlank(message = "Course should be provided")
    private Long course;

    @NotBlank(message = "Examination Board meeting should be provided")
    private Long student;

    @NotBlank(message = "Decision details should be provided")
    private String decisionDetails;

    private Double olddMark; // For scaling decision
    private Double newdMark; // For scaling decision

    private LocalDateTime decisionDate;

    @NotBlank(message = "Recorded by should be provided")
    private Long recordedBy;
}
