package com.edupack.admission.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
public class AdmissionInterview extends BaseEntity {

    @ManyToOne
    private AdmissionStudent student;

    @ManyToOne
    private AdmissionProgram program;

    private LocalDateTime scheduledDate;

    private String interviewer;

    private String location;

    private Integer score;

    private String comments;

    private String status;
}
