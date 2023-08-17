package com.edupack.Recruitment.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services.commands
 * @Date 5/3/2023
 */
@Data
public class CreateRecruitmentStageApprover {
    /* Created by knowhow on 5/3/2023 */

    @JsonIgnore
    private Long id;

    private long approver;

    private long stage;
}
 