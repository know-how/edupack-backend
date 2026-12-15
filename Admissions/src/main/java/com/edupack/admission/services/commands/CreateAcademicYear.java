package com.edupack.admission.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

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

    @NotNull(message = "Academic year should be provided")
    private LocalDate year;

    @Min(value = 1, message = "Please Select semester")
    private long semester;

    @NotNull(message = "Please Select when semester start")
    private LocalDate semester_start;

    @NotNull(message = "Please Select when semester ends")
    private LocalDate semester_end;
}
 