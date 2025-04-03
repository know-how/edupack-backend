package com.edupack.Recruitment.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Recruitment.context.services.commands
 * @DATE : 03/18/2025
 */
@Data
public class CreateApplicantVacantStage {
    @JsonIgnore
    private Long id;

    private Long stage;

    private Long applicantDetail;

    private Long vacant;
}
