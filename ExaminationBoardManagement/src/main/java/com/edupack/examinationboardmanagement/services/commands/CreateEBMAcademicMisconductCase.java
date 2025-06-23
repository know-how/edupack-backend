package com.edupack.examinationboardmanagement.services.commands;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.examinationboardmanagement.Models.EBMAcademicMisconductCase;
import com.edupack.examinationboardmanagement.Models.enums.MisconductPenalty;
import com.edupack.examinationboardmanagement.Models.enums.MisconductStatus;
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
public class CreateEBMAcademicMisconductCase {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Student should be provided")
    private Long student;

    @NotBlank(message = "Course/Module should be provided")
    private Long curriculumCourse;

    @NotBlank(message = "Alleged Infractions should be provided")
    private String allegedInfraction; //description of misconduct

    @NotBlank(message = "Supporting evidence should be provided")
    private String evidence; //path to evidence documents of misconduct

    private LocalDateTime reportingDate;

    @NotBlank(message = "Reporter should be provided")
    private Long reportedBy;

    @Enumerated(EnumType.STRING)
    private MisconductStatus misconductStatus;

    @NotBlank(message = "Committee recommendation should be provided")
    private String committeeRecommendation;


    private String boardDecision;

    @Enumerated(EnumType.STRING)
    private MisconductPenalty penaltyApplied;

    private LocalDateTime decisionDate;

}
