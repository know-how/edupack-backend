package com.edupack.examinationboardmanagement.services.commands;

import com.edupack.admission.Models.AdmissionSemester;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.examinationboardmanagement.Models.EBMBoardDecision;
import com.edupack.examinationboardmanagement.Models.enums.ResultStatus;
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
public class CreateEBMStudentResult {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Student should be provided")
    private Long student;

    @NotBlank(message = "Course/Module should be provided")
    private Long curriculumCourse;

    @NotBlank(message = "Semester should be provided")
    private Long semester;

    private Double finalMark;

    @Column(length = 10)
    private String grade;

    private Boolean passed;

    @Enumerated(EnumType.STRING)
    private ResultStatus resultStatus;

    private LocalDateTime publicationDate;

    @NotBlank(message = "Board decision should be provided")
    private Long boardDecision;
}
