package com.edupack.Leave.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 8/11/2022
 */
@Data
public class CreateLeaveBalance {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Employee should be provided")
    private Long employee;

    @NotBlank(message = "Leave type should be provided")
    private Long leaveType;

    @NotBlank(message = "Balance should be provided")
    private Integer balance;
}
