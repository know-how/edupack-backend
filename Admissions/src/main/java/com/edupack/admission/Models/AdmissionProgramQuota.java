package com.edupack.admission.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Getter
@Setter
@Entity
public class AdmissionProgramQuota extends BaseEntity {

    @ManyToOne
    private AdmissionProgram program;

    @ManyToOne
    private AdmissionSession session;

    private Integer totalSeats;

    private Integer reservedSeats;

    private Integer waitlistLimit;

    private Integer currentAdmittedCount;
}
