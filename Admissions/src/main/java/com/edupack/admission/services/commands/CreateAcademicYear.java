package com.edupack.admission.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.Date;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services.commands
 * @Date 12/11/2022
 */
@Data
public class CreateAcademicYear {
    /* Created by knowhow on 12/11/2022 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Academic year should be provided")
    private LocalDate year;

    @NotBlank(message = "Please Select semester")
    private long semester;

    @NotBlank(message = "Please Select when semester start")
    private LocalDate semester_start;

    @NotBlank(message = "Please Select when semester ends")
    private LocalDate semester_end;
}
 