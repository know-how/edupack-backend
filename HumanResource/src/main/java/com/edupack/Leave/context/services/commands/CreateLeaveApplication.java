package com.edupack.Leave.context.services.commands;

import com.edupack.enums.LeaveStatus;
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
 * @Package com.edupack.Leave.context.Models
 * @Date 15/09/2023
 */
@Data
public class CreateLeaveApplication {
    @JsonIgnore
    private Long id;

    // @Temporal(TemporalType.DATE)
    @NotBlank(message = "Start Date should be provided")
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate startDate;

    // @Temporal(TemporalType.DATE)
    @NotBlank(message = "End Date should be provided")
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate endDate;

    @NotBlank(message = "Employee should be provided")
    private Long employee;

    @NotBlank(message = "Leave Type should be provided")
    private Long leaveType;

    @NotBlank(message = "Reason should be provided")
    private String reason;

    @NotBlank(message = "Status should be provided")
    private LeaveStatus status;
}
