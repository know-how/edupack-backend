package com.edupack.examinationboardmanagement.Models;

import com.edupack.admission.Models.AdmissionSemester;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.examinationboardmanagement.Models.enums.ResultStatus;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMStudentResult;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.Models
 * @DATE : 06/22/2025
 */
@Entity
@Setter
@Getter
public class EBMStudentResult extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private AdmissionStudent student;

    @ManyToOne(fetch = FetchType.LAZY)
    private CurriculumCourse curriculumCourse;

    @ManyToOne(fetch = FetchType.LAZY)
    private AdmissionSemester semester;

    private Double finalMark;

    @Column(length = 10)
    private String grade;

    private Boolean passed;

    @Enumerated(EnumType.STRING)
    private ResultStatus resultStatus;

    private LocalDateTime publicationDate;

    @ManyToOne(fetch = FetchType.LAZY)
    private EBMBoardDecision boardDecision;

    public static EBMStudentResult fromCommand(CreateEBMStudentResult createEBMStudentResult){
        if (createEBMStudentResult.getStudent() == null){
            return null;
        }
        EBMStudentResult ebmStudentResult = new EBMStudentResult();
        ebmStudentResult.update(createEBMStudentResult);
        return ebmStudentResult;
    }

    public void update(CreateEBMStudentResult createEBMStudentResult){
        this.setFinalMark(createEBMStudentResult.getFinalMark());
        this.setGrade(createEBMStudentResult.getGrade());
        this.setPassed(createEBMStudentResult.getPassed());
        this.setResultStatus(createEBMStudentResult.getResultStatus());
    }
}
