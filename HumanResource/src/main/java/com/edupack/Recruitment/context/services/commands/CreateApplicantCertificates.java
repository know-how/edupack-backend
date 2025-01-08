package com.edupack.Recruitment.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services.commands
 * @Date 3/3/2023
 */
@Data
public class CreateApplicantCertificates {
    /* Created by knowhow on 3/3/2023 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Name should be provided")
    private String name;

    @NotBlank(message = "Certificate should be provided")
    private String certificate;

    @NotBlank(message = "Applicant should be providede")
    private Long applicant;
}
 