package com.edupack.Leave.context.services.commands;

import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.persistence.OneToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.NotBlank;
import java.util.Date;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services.commands
 * @Date 15/09/2023
 */
@Data
public class CreateLeaveCalendar {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Leave date should be provided")
    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private Date leaveDate;

    @OneToOne
    private Long leaveType;
}
