package com.edupack.common.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.persistence.Column;
import javax.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.requisition.service.commads
 * @Date 15/11/2022
 */
@Data
public class CreateStage {
    /* Created by knowhow on 15/11/2022 */
    @JsonIgnore
    private long id;

    @NotBlank(message = "Stage name should be provided")
    private String name;


    private boolean enabled;


    private int priority;
}
 