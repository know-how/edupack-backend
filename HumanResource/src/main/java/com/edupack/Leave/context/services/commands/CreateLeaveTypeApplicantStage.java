package com.edupack.Leave.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.context.services.commands
 * @DATE : 05/27/2025
 */
@Data
public class CreateLeaveTypeApplicantStage {
    @JsonIgnore
    private Long id;

    private Long stage;

    private Long applicantDetail;

    private Long leave;
}
