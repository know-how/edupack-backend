package com.edupack.admission.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import java.time.LocalDate;

@Getter
@Setter
@Entity
public class AdmissionApplicantDocument extends BaseEntity {

    @ManyToOne
    private AdmissionStudent student;

    private String documentType;

    private String status;

    private String link;

    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate uploadedDate;
}
