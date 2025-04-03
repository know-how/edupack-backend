package com.edupack.Recruitment.context.services.commands;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.Date;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services.commands
 * @Date 5/3/2023
 */
@Data
public class CreateExperience {
    /* Created by knowhow on 5/3/2023 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Company should be provided")
    private String company;

    @NotBlank(message = "Title/Designation should be provided")
    private String title;

    @NotBlank(message = "Duties should be provided")
    private String duties;

    @JsonDeserialize(using = LocalDateDeserializer.class)
    @JsonFormat(timezone = "Africa/Harare", locale = "en_ZW", shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @NotBlank(message = "Start date should be provided")
    private LocalDate startDate;

    @JsonDeserialize(using = LocalDateDeserializer.class)
    @JsonFormat(timezone = "Africa/Harare", locale = "en_ZW", shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @NotBlank(message = "End date should be provided")
    private LocalDate endDate;

    private Boolean current;

    private long applicant;
}
 