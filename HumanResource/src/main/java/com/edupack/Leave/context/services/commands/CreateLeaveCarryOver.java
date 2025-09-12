package com.edupack.Leave.context.services.commands;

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
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services.commands
 * @Date 15/09/2023
 */
@Data
public class CreateLeaveCarryOver {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Employee should be provided")
    private Long employee;

    @NotBlank(message = "Leave type should be provided")
    private Long leaveType;

    // @Temporal(TemporalType.DATE)
    @NotBlank(message = "Start Date should be provided")
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    @NotBlank(message = "Carry over date should be provided")
    private LocalDate carrOverDate;

    @NotBlank(message = "Carry over amount should be provided")
    private Integer carryOverAmount;
}
