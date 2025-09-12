package com.edupack.admission.services.commands;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.Date;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.admission.services.commands
 * @Date 17/8/2023
 */
@Data
public class CreateAdmissionProgram {
    /* Created by knowhow on 17/8/2023 */

    @JsonIgnore
    private Long id;


//    // @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    @NotBlank(message = "Opening date for applications should be provided")
    private LocalDate applicationStartDate;

//    // @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    @NotBlank(message = "Closing date for applications should be provided")
    private LocalDate applicationClosingDate;

    @NotBlank(message = "Admission programme should be provided")
    private Long program;
}
 