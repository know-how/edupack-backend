package com.edupack.admission.services.commands;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateAcademicYearRequest {

    @JsonIgnore
    private Long id;

    /** Accepts either "yyyy" (2026) or a full "dd/MM/yyyy" date. */
    private String year;

    private Long semester;

    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate semesterStart;

    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate semesterEnd;
}
