package com.edupack.Leave.context.services.commands;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.Models
 * @Date 15/09/2023
 */
@Data
public class CreateLeaveAccrual {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Employee should be provided")
    private Long employee;

//    @NotBlank(message = "Leave Type should be provided")
//    private Long leaveType;

    // @Temporal(TemporalType.DATE)
    @NotBlank(message = "Start Date should be provided")
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    @NotBlank(message = "Accrual date should be provided")
    private LocalDate accrualDate;

    @NotBlank(message = "Accrual Amount should be provided")
    private Double accrualDays;
}
