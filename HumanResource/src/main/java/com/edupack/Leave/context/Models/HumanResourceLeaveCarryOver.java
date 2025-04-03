package com.edupack.Leave.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Leave.context.services.commands.CreateLeaveCarryOver;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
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
@Entity
@Getter
@Setter
public class HumanResourceLeaveCarryOver extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private HumanResourceEmployee employee;

    @OneToOne
    private HumanResourceLeaveType leaveType;

    @Temporal(TemporalType.DATE)
    @NotBlank(message = "Start Date should be provided")
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate carryOverDate;

    private Integer carryOverAmount;

    public static HumanResourceLeaveCarryOver fromCommand(CreateLeaveCarryOver createLeaveCarryOver){
        if (createLeaveCarryOver == null){
            return null;
        }

        HumanResourceLeaveCarryOver humanResourceLeaveCarryOver = new HumanResourceLeaveCarryOver();
        humanResourceLeaveCarryOver.update(createLeaveCarryOver);
        return humanResourceLeaveCarryOver;
    }

    public void update(CreateLeaveCarryOver updateLeaveCarryOver){
        this.setCarryOverAmount(updateLeaveCarryOver.getCarryOverAmount());
        this.setCarryOverDate(getCarryOverDate());
    }

}
